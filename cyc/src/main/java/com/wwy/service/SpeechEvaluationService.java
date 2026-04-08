package com.wwy.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.wwy.entity.SpeechEvaluationResult;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileInputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;

@Slf4j
@Service
public class SpeechEvaluationService {
    
    @Value("${xunfei.client.appid}")
    private String appId;
    
    @Value("${xunfei.client.apiKey}")
    private String apiKey;
    
    @Value("${xunfei.client.apiSecret}")
    private String apiSecret;
    
    private static final String hostUrl = "https://ise-api.xfyun.cn/v2/open-ise";
    private static final String sub = "ise";
    private static final String ent = "cn_vip";
    private static final String category = "read_sentence";
    
    public static final int StatusFirstFrame = 0;
    public static final int StatusContinueFrame = 1;
    public static final int StatusLastFrame = 2;
    
    private static final Gson gson = new Gson();
    
    private static final int MAX_AUDIO_SIZE = 1024 * 1024 * 10; // 10MB
    private static final int FRAME_SIZE = 1280;
    private static final int FRAME_INTERVAL = 40;
    
    // 创建一个处理队列，确保一次只处理一个请求
    private final BlockingQueue<EvaluationTask> taskQueue = new LinkedBlockingQueue<>();
    
    // 任务处理线程
    private final ExecutorService taskProcessor = Executors.newSingleThreadExecutor();
    
    // 初始化队列处理器
    {
        taskProcessor.submit(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    EvaluationTask task = taskQueue.take(); // 阻塞等待直到有任务
                    log.info("开始处理语音评测任务: {}", task.getId());
                    try {
                        processEvaluationTask(task);
                    } catch (Exception e) {
                        log.error("处理语音评测任务失败: {}", e.getMessage(), e);
                        SpeechEvaluationResult errorResult = new SpeechEvaluationResult();
                        errorResult.setErrorMessage("处理语音评测任务失败: " + e.getMessage());
                        task.getFuture().complete(errorResult);
                    }
                    log.info("语音评测任务处理完成: {}", task.getId());
                }
            } catch (InterruptedException e) {
                log.info("语音评测队列处理器已停止");
                Thread.currentThread().interrupt();
            }
        });
    }
    
    private String extractPureTextFromAsrResult(String asrResult) {
        try {
            log.info("Raw ASR result: {}", asrResult);
            
            // 尝试解析 JSON
            JsonObject jsonObject = JsonParser.parseString(asrResult).getAsJsonObject();
            log.debug("Parsed JSON object: {}", jsonObject);
            
            // 检查是否有 data 字段
            if (!jsonObject.has("data")) {
                log.error("No 'data' field in ASR result");
                return "";
            }
            
            JsonObject data = jsonObject.getAsJsonObject("data");
            if (!data.has("result")) {
                log.error("No 'result' field in data object");
                return "";
            }
            
            JsonObject result = data.getAsJsonObject("result");
            if (!result.has("lattice")) {
                log.error("No 'lattice' field in result object");
                return "";
            }
            
            JsonArray lattice = result.getAsJsonArray("lattice");
            if (lattice.size() == 0) {
                log.error("Empty lattice array");
                return "";
            }
            
            StringBuilder text = new StringBuilder();
            
            // 遍历所有 lattice 元素
            for (JsonElement latticeElement : lattice) {
                JsonObject json1best = latticeElement.getAsJsonObject()
                    .getAsJsonObject("json_1best");
                if (json1best == null) continue;
                
                JsonObject st = json1best.getAsJsonObject("st");
                if (st == null) continue;
                
                JsonArray rt = st.getAsJsonArray("rt");
                if (rt == null) continue;
                
                for (JsonElement rtElement : rt) {
                    JsonArray ws = rtElement.getAsJsonObject().getAsJsonArray("ws");
                    if (ws == null) continue;
                    
                    for (JsonElement wsElement : ws) {
                        JsonArray cw = wsElement.getAsJsonObject().getAsJsonArray("cw");
                        if (cw != null && cw.size() > 0) {
                            JsonObject wordObj = cw.get(0).getAsJsonObject();
                            if (wordObj.has("w")) {
                                String word = wordObj.get("w").getAsString();
                                // 只添加非空的词
                                if (!word.trim().isEmpty()) {
                                    text.append(word);
                                }
                            }
                        }
                    }
                }
            }
            
            String extractedText = text.toString();
            log.info("Successfully extracted text from ASR result: {}", extractedText);
            return extractedText;
            
        } catch (Exception e) {
            log.error("Failed to extract text from ASR result: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 提交评测任务到队列
     */
    public CompletableFuture<SpeechEvaluationResult> evaluateAudio(String audioPath, String asrText) {
        CompletableFuture<SpeechEvaluationResult> future = new CompletableFuture<>();
        
        try {
            log.info("提交语音评测任务，识别文本: {}", asrText);
            
            // 验证音频文件
            File audioFile = new File(audioPath);
            if (!audioFile.exists() || audioFile.length() > MAX_AUDIO_SIZE) {
                throw new RuntimeException("Audio file does not exist or exceeds size limit");
            }

            // 创建任务并加入队列
            EvaluationTask task = new EvaluationTask(
                UUID.randomUUID().toString(),
                audioFile,
                asrText,
                future
            );
            
            taskQueue.offer(task);
            log.info("语音评测任务已提交到队列: {}, 当前队列长度: {}", task.getId(), taskQueue.size());
            
            // 添加超时处理
            CompletableFuture.delayedExecutor(90, TimeUnit.SECONDS).execute(() -> {
                if (!future.isDone()) {
                    log.warn("语音评测任务超时: {}", task.getId());
                    SpeechEvaluationResult timeoutResult = new SpeechEvaluationResult();
                    timeoutResult.setErrorMessage("语音评测服务超时");
                    future.complete(timeoutResult);
                }
            });
            
        } catch (Exception e) {
            log.error("提交语音评测任务失败: {}", e.getMessage(), e);
            SpeechEvaluationResult errorResult = new SpeechEvaluationResult();
            errorResult.setErrorMessage("提交评测任务失败: " + e.getMessage());
            future.complete(errorResult);
        }
        
        return future;
    }
    
    /**
     * 实际处理评测任务
     */
    private void processEvaluationTask(EvaluationTask task) {
        log.info("开始处理语音评测，任务ID: {}, 识别文本: {}", task.getId(), task.getAsrText());
        
        try {
            // 创建WebSocket连接
            String url = getAuthUrl(hostUrl, apiKey, apiSecret);
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(90, TimeUnit.SECONDS)  // 增加到90秒
                    .writeTimeout(90, TimeUnit.SECONDS) // 增加到90秒
                    .build();

            Request request = new Request.Builder().url(url).build();
            CountDownLatch latch = new CountDownLatch(1);
            
            WebSocket webSocket = client.newWebSocket(request, new WebSocketListener() {
                private final SpeechEvaluationResult result = new SpeechEvaluationResult();
                
                @Override
                public void onOpen(WebSocket webSocket, Response response) {
                    try {
                        // 发送初始化参数
                        ParamBuilder p = new ParamBuilder();
                        p.add("common", new ParamBuilder()
                                .add("app_id", appId))
                                .add("business", new ParamBuilder()
                                        .add("category", category)
                                        .add("rstcd", "utf8")
                                        .add("group", "adult")
                                        .add("sub", sub)
                                        .add("ent", ent)
                                        .add("tte", "utf-8")
                                        .add("cmd", "ssb")
                                        .add("auf", "audio/L16;rate=16000")
                                        .add("aue", "raw")
                                        .add("text", '\uFEFF' + task.getAsrText()))
                                .add("data", new ParamBuilder()
                                        .add("status", 0)
                                        .add("data", ""));
                        
                        webSocket.send(p.toString());
                        
                        // 在新线程中发送音频数据
                        new Thread(() -> {
                            try {
                                byte[] buffer = new byte[FRAME_SIZE];
                                try (FileInputStream fs = new FileInputStream(task.getAudioFile())) {
                                    int status = StatusFirstFrame;
                                    
                                    while (true) {
                                        int len = fs.read(buffer);
                                        if (len == -1) {
                                            // 发送结束帧
                                            send(webSocket, 4, StatusLastFrame, "");
                                            log.info("任务 {} 音频数据传输完成", task.getId());
                                            return;
                                        }
                                        
                                        if (status == StatusFirstFrame) {
                                            send(webSocket, 1, StatusFirstFrame, Base64.getEncoder().encodeToString(Arrays.copyOf(buffer, len)));
                                            status = StatusContinueFrame;
                                        } else {
                                            send(webSocket, 2, StatusContinueFrame, Base64.getEncoder().encodeToString(Arrays.copyOf(buffer, len)));
                                        }
                                        
                                        Thread.sleep(FRAME_INTERVAL);
                                    }
                                }
                            } catch (Exception e) {
                                log.error("任务 {} 发送音频数据错误: {}", task.getId(), e.getMessage());
                                webSocket.close(1000, "Error sending audio data");
                                latch.countDown();
                            }
                        }).start();
                        
                    } catch (Exception e) {
                        log.error("任务 {} onOpen错误: {}", task.getId(), e.getMessage());
                        result.setErrorMessage("Failed to start evaluation: " + e.getMessage());
                        webSocket.close(1000, "Error occurred");
                        task.getFuture().complete(result);
                        latch.countDown();
                    }
                }
                
                @Override
                public void onMessage(WebSocket webSocket, String text) {
                    IseNewResponseData resp = gson.fromJson(text, IseNewResponseData.class);
                    if (resp != null) {
                        log.info("任务 {} 收到消息: {}", task.getId(), text);
                        if (resp.getCode() != 0) {
                            log.error("任务 {} code=>{} error=>{} sid={}", task.getId(), resp.getCode(), resp.getMessage(), resp.getSid());
                            log.error("错误码查询链接：https://www.xfyun.cn/document/error-code");
                            return;
                        }
                        
                        if (resp.getData() != null) {
                            if (resp.getData().getStatus() == 2) {
                                try {
                                    String xmlResult = new String(Base64.getDecoder().decode(resp.getData().getData()), "UTF-8");
                                    log.info("任务 {} 最终识别结果: {}", task.getId(), xmlResult);
                                    parseXmlResult(xmlResult, result);
                                    result.setAsrText(task.getAsrText());
                                    task.getFuture().complete(result);
                                    webSocket.close(1000, "评测完成");
                                    latch.countDown();
                                } catch (Exception e) {
                                    log.error("任务 {} 解析评测结果失败", task.getId(), e);
                                    task.getFuture().completeExceptionally(e);
                                    latch.countDown();
                                }
                            }
                        }
                    }
                }
                
                @Override
                public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                    log.error("任务 {} 连接失败: {}", task.getId(), t.getMessage(), t);
                    result.setErrorMessage("语音评测服务连接失败: " + t.getMessage());
                    task.getFuture().complete(result);
                    latch.countDown();
                }
                
                @Override
                public void onClosing(WebSocket webSocket, int code, String reason) {
                    log.info("任务 {} 连接关闭中: code={}, reason={}", task.getId(), code, reason);
                    webSocket.close(1000, "客户端主动关闭");
                    latch.countDown();
                }
                
                @Override
                public void onClosed(WebSocket webSocket, int code, String reason) {
                    log.info("任务 {} 连接已关闭: code={}, reason={}", task.getId(), code, reason);
                    latch.countDown();
                }
            });
            
            // 等待任务完成或超时
            boolean completed = latch.await(90, TimeUnit.SECONDS);
            if (!completed) {
                log.warn("任务 {} 等待结果超时", task.getId());
                if (!task.getFuture().isDone()) {
                    SpeechEvaluationResult timeoutResult = new SpeechEvaluationResult();
                    timeoutResult.setErrorMessage("语音评测服务响应超时");
                    task.getFuture().complete(timeoutResult);
                }
            }
            
        } catch (Exception e) {
            log.error("处理任务 {} 时发生异常: {}", task.getId(), e.getMessage(), e);
            SpeechEvaluationResult errorResult = new SpeechEvaluationResult();
            errorResult.setErrorMessage("语音评测服务异常: " + e.getMessage());
            task.getFuture().complete(errorResult);
        }
    }
    
    private void send(WebSocket webSocket, int aus, int status, String data) {
        ParamBuilder p = new ParamBuilder();
        p.add("business", new ParamBuilder()
                .add("cmd", "auw")
                .add("aus", aus))
                .add("data", new ParamBuilder()
                        .add("status", status)
                        .add("data", data));
        webSocket.send(p.toString());
    }
    
    private String getAuthUrl(String hostUrl, String apiKey, String apiSecret) throws Exception {
        URL url = new URL(hostUrl);
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = format.format(new Date());
        StringBuilder builder = new StringBuilder("host: ").append(url.getHost()).append("\n")
                .append("date: ").append(date).append("\n")
                .append("GET ").append(url.getPath()).append(" HTTP/1.1");
        Charset charset = Charset.forName("UTF-8");
        Mac mac = Mac.getInstance("hmacsha256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(charset), "hmacsha256");
        mac.init(spec);
        byte[] hexDigits = mac.doFinal(builder.toString().getBytes(charset));
        String sha = Base64.getEncoder().encodeToString(hexDigits);
        
        String authorization = String.format("api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"", apiKey, "hmac-sha256", "host date request-line", sha);
        String authBase = Base64.getEncoder().encodeToString(authorization.getBytes(charset));
        return String.format("%s?authorization=%s&date=%s&host=%s", hostUrl, URLEncoder.encode(authBase), URLEncoder.encode(date), url.getHost());
    }
    
    /**
     * 评测任务封装类
     */
    private static class EvaluationTask {
        private final String id;
        private final File audioFile;
        private final String asrText;
        private final CompletableFuture<SpeechEvaluationResult> future;
        
        public EvaluationTask(String id, File audioFile, String asrText, CompletableFuture<SpeechEvaluationResult> future) {
            this.id = id;
            this.audioFile = audioFile;
            this.asrText = asrText;
            this.future = future;
        }
        
        public String getId() {
            return id;
        }
        
        public File getAudioFile() {
            return audioFile;
        }
        
        public String getAsrText() {
            return asrText;
        }
        
        public CompletableFuture<SpeechEvaluationResult> getFuture() {
            return future;
        }
    }
    
    private static class IseNewResponseData {
        private int code;
        private String message;
        private String sid;
        private Data data;
        
        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getSid() { return sid; }
        public void setSid(String sid) { this.sid = sid; }
        public Data getData() { return data; }
        public void setData(Data data) { this.data = data; }
    }
    
    private static class Data {
        private int status;
        private String data;
        
        public int getStatus() { return status; }
        public void setStatus(int status) { this.status = status; }
        public String getData() { return data; }
        public void setData(String data) { this.data = data; }
    }
    
    public static class ParamBuilder {
        private JsonObject jsonObject = new JsonObject();
        
        public ParamBuilder add(String key, String val) {
            jsonObject.addProperty(key, val);
            return this;
        }
        
        public ParamBuilder add(String key, int val) {
            jsonObject.addProperty(key, val);
            return this;
        }
        
        public ParamBuilder add(String key, boolean val) {
            jsonObject.addProperty(key, val);
            return this;
        }
        
        public ParamBuilder add(String key, float val) {
            jsonObject.addProperty(key, val);
            return this;
        }
        
        public ParamBuilder add(String key, JsonObject val) {
            jsonObject.add(key, val);
            return this;
        }
        
        public ParamBuilder add(String key, ParamBuilder val) {
            jsonObject.add(key, val.jsonObject);
            return this;
        }
        
        @Override
        public String toString() {
            return jsonObject.toString();
        }
    }
    
    private void parseXmlResult(String xmlResult, SpeechEvaluationResult result) {
        try {
            log.info("开始解析XML评测结果: {}", xmlResult);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // 安全设置
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false); // 安全设置
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(new StringReader(xmlResult)));

            // 设置原始XML用于调试
            Map<String, Double> scores = new HashMap<>();
            result.setScores(scores);
            
            // 标记是否从任何地方获取到了评分
            boolean foundAnyScore = false;
            
            try {
                // 尝试从read_sentence获取总分
                Element readSentenceElement = (Element) document.getElementsByTagName("read_sentence").item(0);
                if (readSentenceElement != null) {
                    // 获取总分
                    double totalScore = getDoubleAttribute(readSentenceElement, "total_score", 0.0);
                    if (totalScore > 0) {
                        result.setTotalScore(totalScore);
                        scores.put("total", totalScore);
                        foundAnyScore = true;
                    }
                    
                    // 获取节奏分
                    double rhythmScore = getDoubleAttribute(readSentenceElement, "rhythm_score", 0.0);
                    if (rhythmScore > 0) {
                    result.setRhythmScore(rhythmScore);
                        scores.put("rhythm", rhythmScore);
                        foundAnyScore = true;
                    }
                    
                    log.info("从read_sentence获取到基本分数: totalScore={}, rhythmScore={}", totalScore, rhythmScore);
                }
            } catch (Exception e) {
                log.warn("从read_sentence解析评分失败: {}", e.getMessage());
            }
            
            try {
                // 尝试从rec_paper的sentence获取详细分数
                Element recPaperElement = (Element) document.getElementsByTagName("rec_paper").item(0);
                if (recPaperElement != null) {
                    NodeList sentences = recPaperElement.getElementsByTagName("sentence");
                    
                    if (sentences.getLength() > 0) {
                        for (int i = 0; i < sentences.getLength(); i++) {
                            Element sentence = (Element) sentences.item(i);
                            
                            // 尝试获取所有可能的得分项
                            if (tryAddScore(sentence, "total_score", "total", scores)) foundAnyScore = true;
                            if (tryAddScore(sentence, "fluency_score", "fluency", scores)) foundAnyScore = true;
                            if (tryAddScore(sentence, "integrity_score", "integrity", scores)) foundAnyScore = true;
                            if (tryAddScore(sentence, "phone_score", "pronunciation", scores)) foundAnyScore = true;
                            if (tryAddScore(sentence, "tone_score", "tone", scores)) foundAnyScore = true;
                            if (tryAddScore(sentence, "rhythm_score", "rhythm", scores)) foundAnyScore = true;
                            
                            // 设置实体类属性
                            result.setFluencyScore(scores.getOrDefault("fluency", 0.0));
                            result.setIntegrityScore(scores.getOrDefault("integrity", 0.0));
                            result.setPronunciationScore(scores.getOrDefault("pronunciation", 0.0));
                    
                            // 如果没有从read_sentence获取到总分，从sentence获取
                            if (result.getTotalScore() == 0 && scores.containsKey("total")) {
                                result.setTotalScore(scores.get("total"));
                            }
                            
                            // 获取第一个句子的评分后退出
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("从rec_paper解析评分失败: {}", e.getMessage());
            }
            
            // 如果没有找到任何评分，尝试从错误信息中提取
            if (!foundAnyScore) {
                try {
                    // 尝试从错误信息中提取
                    Element errorElement = (Element) document.getElementsByTagName("error").item(0);
                    if (errorElement != null) {
                        String message = errorElement.getTextContent();
                        if (message != null && !message.isEmpty()) {
                            log.warn("从XML中发现错误信息: {}", message);
                            result.setErrorMessage("评测服务返回错误: " + message);
                        }
                    }
                } catch (Exception e) {
                    log.warn("尝试提取错误信息失败: {}", e.getMessage());
                }
                    }
                    
            // 添加基本反馈文本
            List<String> feedback = new ArrayList<>();
            
            if (result.getTotalScore() > 80) {
                feedback.add("发音清晰流畅，表达自然");
            } else if (result.getTotalScore() > 60) {
                feedback.add("发音基本清晰，表达较为流畅");
            } else if (result.getTotalScore() > 0) {
                feedback.add("建议提高发音清晰度和语言流畅性");
            } else {
                // 如果没有评分但有错误信息
                if (result.getErrorMessage() != null) {
                    feedback.add("评测服务遇到问题，无法获取评分");
                } else {
                    feedback.add("未能获取有效评分");
                }
            }
            
            result.setFeedback(feedback);
            
            log.info("解析评测结果成功: totalScore={}, scores={}, foundAnyScore={}", 
                result.getTotalScore(), result.getScores(), foundAnyScore);
                
            // 如果没有分数但也没有错误信息，设置一个默认错误
            if (!foundAnyScore && result.getErrorMessage() == null) {
                result.setErrorMessage("无法从评测结果中提取有效分数");
            }
        } catch (Exception e) {
            log.error("解析XML评测结果失败", e);
            result.setErrorMessage("评测结果解析失败: " + e.getMessage());
        }
    }
    
    private boolean tryAddScore(Element element, String attributeName, String scoreName, Map<String, Double> scores) {
        try {
            double score = getDoubleAttribute(element, attributeName, -1.0);
            if (score >= 0) {
                scores.put(scoreName, score);
                log.debug("解析到评分 {}: {}", scoreName, score);
                return true;
            }
        } catch (Exception e) {
            log.debug("获取属性{}失败: {}", attributeName, e.getMessage());
        }
        return false;
    }
    
    private double getDoubleAttribute(Element element, String attributeName, double defaultValue) {
        try {
            String value = element.getAttribute(attributeName);
            if (value != null && !value.isEmpty()) {
            return Double.parseDouble(value);
            }
        } catch (NumberFormatException e) {
            log.warn("解析属性{}为double失败", attributeName, e);
        }
        return defaultValue;
    }
}
