package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.entity.*;
import com.wwy.service.AsyncProcessService;
import com.wwy.service.AiInterviewAnswerService;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wwy.service.SpeechEvaluationService;
import com.wwy.utils.xunfeitest.XfyunSpeedTranscribeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/interview")
@CrossOrigin(origins = "*")
public class InterviewController {

    private static final Logger log = LoggerFactory.getLogger(InterviewController.class);

    @Value("${xunfei.client.appid}")
    private String xunfeiAppId;

    @Value("${xunfei.client.apiKey}")
    private String xunfeiApiKey;

    @Value("${xunfei.client.apiSecret}")
    private String xunfeiApiSecret;

    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;

    @Value("${flask.api.url:http://127.0.0.1:5000}")
    private String flaskApiUrl;

    @Autowired
    private SpeechEvaluationService speechEvaluationService;  // 注入语音评测服务

    @Autowired
    private AsyncProcessService asyncProcessService; // 注入异步处理服务
    
    @Autowired
    private AiInterviewAnswerService aiInterviewAnswerService; // 注入答案服务

    @PostMapping("/upload-video")
    public Result uploadVideo(@RequestParam("video") MultipartFile video,
                              @RequestParam("question") String question,
                              @RequestParam(value = "appendMode", defaultValue = "false") boolean appendMode,
                              @RequestHeader("userId") String userId,
                              @RequestHeader("token") String token) {
        try {
            // 1. 获取项目根目录下的test目录
            String projectRoot = System.getProperty("user.dir");
            Path testPath = Paths.get(projectRoot, "src", "main", "resources", "test");
            if (!Files.exists(testPath)) {
                Files.createDirectories(testPath);
            }
    
            // 2. 生成唯一的文件名
            String videoFileName = "video_" + UUID.randomUUID().toString() + ".webm";
            String audioFileName = "audio_" + UUID.randomUUID().toString() + ".wav";
            // 3. 保存视频到test目录
            File tempVideo = new File(testPath.toFile(), videoFileName);
            video.transferTo(tempVideo);
    
            // --- 优化：音频处理和视频处理并行 ---
            java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(2);

            // 音频处理任务
            java.util.concurrent.Callable<Map<String, Object>> audioTask = () -> {
                Map<String, Object> audioResult = new HashMap<>();
            File tempAudio = new File(testPath.toFile(), audioFileName);
                String asrText = "";
                SpeechEvaluationResult evaluationResult = null;
                try {
                    // 提取音频
                    String ffmpegCmd = String.format("%s -i %s -acodec pcm_s16le -ar 16000 -ac 1 -f wav %s -y",
                            ffmpegPath, tempVideo.getAbsolutePath(), tempAudio.getAbsolutePath());
            Process process = Runtime.getRuntime().exec(ffmpegCmd);
            process.waitFor();
    
                    // 语音识别
            try (FileInputStream fis = new FileInputStream(tempAudio)) {
                asrText = XfyunSpeedTranscribeService.transcribe(
                    tempAudio.getAbsolutePath(),
                    xunfeiAppId,
                    xunfeiApiKey,
                    xunfeiApiSecret
                );
            }
    
                    // 语音评测
            try {
                evaluationResult = speechEvaluationService
                    .evaluateAudio(tempAudio.getAbsolutePath(), asrText)
                    .get(90, TimeUnit.SECONDS); // 增加超时时间到90秒，与队列处理保持一致
                        log.info("语音评测结果: {}", evaluationResult);
                        
                // 检查评测结果是否有效
                if (evaluationResult != null) {
                    // 即使有错误信息也先保存，用于调试
                    log.info("语音评测完成，状态: {}", 
                        evaluationResult.getErrorMessage() != null ? "失败: " + evaluationResult.getErrorMessage() : "成功");
                    
                    // 即使评测服务报错，我们也继续处理，只要能获取到文本内容
                    if (evaluationResult.getErrorMessage() != null && !asrText.isEmpty()) {
                        log.warn("语音评测出错但语音识别成功，将继续处理: {}", evaluationResult.getErrorMessage());
                    }
                }
            } catch (Exception e) {
                log.error("语音评测失败", e);
                evaluationResult = new SpeechEvaluationResult();
                evaluationResult.setErrorMessage("语音评测服务暂时不可用");
            }
                } catch (Exception e) {
                    log.error("音频处理失败", e);
                } finally {
                    // 清理音频文件
                    tempAudio.delete();
                }
                audioResult.put("asrText", asrText);
                audioResult.put("evaluationResult", evaluationResult);
                return audioResult;
            };

            // 视频处理任务
            java.util.concurrent.Callable<Map<String, Object>> videoTask = () -> {
                Map<String, Object> videoResult = new HashMap<>();
            String frameDir = testPath + "/frames_" + UUID.randomUUID();
            new File(frameDir).mkdirs();
                try {
                    String ffmpegFrameCmd = String.format("%s -i %s -vf fps=1 %s/frame_%%03d.jpg", 
                            ffmpegPath, tempVideo.getAbsolutePath(), frameDir);
            Runtime.getRuntime().exec(ffmpegFrameCmd).waitFor();
            File[] frames = new File(frameDir).listFiles();
            List<Map<String, Object>> poseResults = new java.util.ArrayList<>();
            RestTemplate restTemplate = new RestTemplate();
            for (File frame : frames) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
                body.add("frame", new FileSystemResource(frame));
                org.springframework.http.HttpEntity<MultiValueMap<String, Object>> requestEntity = new org.springframework.http.HttpEntity<>(body, headers);
                        ResponseEntity<Map> response = restTemplate.postForEntity(flaskApiUrl + "/analyze_pose", requestEntity, Map.class);
                poseResults.add(response.getBody());
            }
            // --- 肢体分数聚合 ---
            double avgEyeFocus = poseResults.stream().mapToDouble(r -> r.get("eye_focus") instanceof Number ? ((Number)r.get("eye_focus")).doubleValue() : 0).average().orElse(0);
            double avgHandActivity = poseResults.stream().mapToDouble(r -> r.get("hand_activity") instanceof Number ? ((Number)r.get("hand_activity")).doubleValue() : 0).average().orElse(0);
            double avgHandPosition = poseResults.stream().mapToDouble(r -> r.get("hand_position") instanceof Number ? ((Number)r.get("hand_position")).doubleValue() : 0).average().orElse(0);
            double avgHeadTilt = poseResults.stream().mapToDouble(r -> r.get("head_tilt") instanceof Number ? ((Number)r.get("head_tilt")).doubleValue() : 0).average().orElse(0);
            double avgLeanScore = poseResults.stream().mapToDouble(r -> r.get("lean_score") instanceof Number ? ((Number)r.get("lean_score")).doubleValue() : 0).average().orElse(0);
            double avgPostureStraight = poseResults.stream().mapToDouble(r -> r.get("posture_straight") instanceof Number ? ((Number)r.get("posture_straight")).doubleValue() : 0).average().orElse(0);
            double avgShoulderTwist = poseResults.stream().mapToDouble(r -> r.get("shoulder_twist") instanceof Number ? ((Number)r.get("shoulder_twist")).doubleValue() : 0).average().orElse(0);
            double avgHandsVisible = poseResults.stream().mapToDouble(r -> r.get("hands_visible") instanceof Number ? ((Number)r.get("hands_visible")).doubleValue() : 0).average().orElse(0);

            // --- 表情分数聚合 ---
            Map<String, Double> expressionSum = new HashMap<>();
            String[] expressionKeys = new String[]{"happy", "serious", "surprised", "sad", "confused", "neutral"};
            for (String key : expressionKeys) {
                expressionSum.put(key, 0.0);
            }
            int frameCount = poseResults.size();
            for (Map frame : poseResults) {
                Map expr = (Map) frame.get("expression");
                if (expr != null && expr.get("all_scores") instanceof Map) {
                    Map allScores = (Map) expr.get("all_scores");
                    for (String key : expressionKeys) {
                        Object v = allScores.get(key);
                        if (v instanceof Number) {
                            expressionSum.put(key, expressionSum.get(key) + ((Number) v).doubleValue());
                        }
                    }
                }
            }
            Map<String, Double> expressionAvg = new HashMap<>();
            for (String key : expressionKeys) {
                expressionAvg.put(key, frameCount > 0 ? expressionSum.get(key) / frameCount : 0.0);
            }

            // --- 返回聚合结果 ---
            Map<String, Object> poseSummary = new HashMap<>();
            poseSummary.put("eye_focus", avgEyeFocus);
            poseSummary.put("hand_activity", avgHandActivity);
            poseSummary.put("hand_position", avgHandPosition);
            poseSummary.put("head_tilt", avgHeadTilt);
            poseSummary.put("lean_score", avgLeanScore);
            poseSummary.put("posture_straight", avgPostureStraight);
            poseSummary.put("shoulder_twist", avgShoulderTwist);
            poseSummary.put("hands_visible", avgHandsVisible);

                    videoResult.put("poseSummary", poseSummary);
                    videoResult.put("expressionAvg", expressionAvg);
                } catch (Exception e) {
                    log.error("视频处理失败", e);
                } finally {
                    // 清理帧图片
                    File dir = new File(frameDir);
                    if (dir.exists() && dir.isDirectory()) {
                        for (File frame : dir.listFiles()) frame.delete();
                        dir.delete();
                    }
                }
                return videoResult;
            };

            java.util.concurrent.Future<Map<String, Object>> audioFuture = executor.submit(audioTask);
            java.util.concurrent.Future<Map<String, Object>> videoFuture = executor.submit(videoTask);

            // 等待两个任务都完成
            Map<String, Object> audioResult = audioFuture.get();
            Map<String, Object> videoResult = videoFuture.get();
            executor.shutdown();

            // 8. 调用AI点评接口（保持原逻辑）
            String asrText = audioResult != null ? (String) audioResult.get("asrText") : "";
            SpeechEvaluationResult evaluationResult = audioResult != null ? (SpeechEvaluationResult) audioResult.get("evaluationResult") : null;
            Map<String, Object> poseSummary = videoResult != null ? (Map<String, Object>) videoResult.get("poseSummary") : null;
            Map<String, Double> expressionAvg = videoResult != null ? (Map<String, Double>) videoResult.get("expressionAvg") : null;

            Map<String, Object> result = new HashMap<>();
            result.put("text", asrText);  // 识别文本
            result.put("evaluation", evaluationResult);  // 语音评测结果
            result.put("pose", poseSummary);
            result.put("expression", expressionAvg);
    
            // 修改条件：只要获取到了语音识别结果就进行AI点评，不再要求评测结果必须成功
            if (evaluationResult != null && (evaluationResult.getErrorMessage() == null || !asrText.isEmpty())) {
                com.wwy.dto.InterviewFeedbackRequest req = new com.wwy.dto.InterviewFeedbackRequest();
                req.setQuestion(question);
                req.setAnswer(asrText);
                req.setAppendMode(appendMode);
                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.add("userId", userId);
                headers.add("token", token);
                headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
                org.springframework.http.HttpEntity<Object> entity = new org.springframework.http.HttpEntity<>(req, headers);
                org.springframework.http.ResponseEntity<com.wwy.common.Result> feedbackResp =
                        new RestTemplate().postForEntity("http://localhost:8080/api/interview/ai-feedback", entity, com.wwy.common.Result.class);
                // 添加AI点评结果到返回值
                if (feedbackResp.getBody() != null) {
                    Object feedbackData = feedbackResp.getBody().getData();
                    if (feedbackData instanceof java.util.LinkedHashMap) {
                        java.util.LinkedHashMap<String, String> feedbackMap = (java.util.LinkedHashMap<String, String>) feedbackData;
                        result.put("comment", feedbackMap.get("comment"));
                        result.put("followup", feedbackMap.get("followup"));
                    }
                }
            }
    
            // 9. 清理临时视频文件
            tempVideo.delete();
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("处理失败: " + e.getMessage());
        }
    }

    /**
     * 快速反馈接口 - 先进行语音识别，然后基于实际回答进行AI点评
     */
    @PostMapping("/quick-feedback")
    public Result quickFeedback(@RequestBody Map<String, Object> params,
                                @RequestHeader("userId") String userId,
                                @RequestHeader("token") String token) {
        try {
            // 参数验证
            if (params == null) {
                return Result.error("参数不能为空");
            }
            
            String question = (String) params.get("question");
            String videoUrl = (String) params.get("videoUrl");
            Long sessionId = params.containsKey("sessionId") ? Long.parseLong(params.get("sessionId").toString()) : null;
            Long questionId = params.containsKey("questionId") && params.get("questionId") != null ? 
                            Long.parseLong(params.get("questionId").toString()) : null;
            boolean appendMode = (boolean) params.getOrDefault("appendMode", false);
            
            // 检查是否已存在使用相同videoUrl的记录，避免重复创建
            List<AiInterviewAnswer> existingAnswers = aiInterviewAnswerService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiInterviewAnswer>()
                    .eq(AiInterviewAnswer::getVideoUrl, videoUrl)
                    .eq(sessionId != null, AiInterviewAnswer::getSessionId, sessionId)
                    .eq(questionId != null, AiInterviewAnswer::getQuestionId, questionId)
            );
            
            AiInterviewAnswer answer;
            Long answerId;
            
            if (!existingAnswers.isEmpty()) {
                // 使用现有记录，避免创建重复条目
                log.info("快速模式: 找到现有视频记录，不再创建新记录 videoUrl={}", videoUrl);
                answer = existingAnswers.get(0);
                answerId = answer.getId();
            } else {
                // 1. 创建一条答题记录，状态为"处理中"
                answer = new AiInterviewAnswer();
                answer.setSessionId(sessionId);
                answer.setQuestionId(questionId);
                answer.setQuestion(question);
                answer.setVideoUrl(videoUrl);
                answer.setCreatedAt(new java.util.Date());
                answer.setStatus("处理中");
                
                // 保存答题记录
                aiInterviewAnswerService.save(answer);
                answerId = answer.getId();
                log.info("快速模式: 创建新答题记录 answerId={}", answerId);
            }
            
            // 2. 下载视频并提取音频进行语音识别（快速模式下只执行这一步，不进行其他分析）
            String projectRoot = System.getProperty("user.dir");
            Path testPath = Paths.get(projectRoot, "src", "main", "resources", "test");
            if (!Files.exists(testPath)) {
                Files.createDirectories(testPath);
            }
            
            // 下载视频
            String videoFileName = "video_" + UUID.randomUUID().toString() + ".webm";
            String audioFileName = "audio_" + UUID.randomUUID().toString() + ".wav";
            
            File tempVideo = null;
            File tempAudio = null;
            String asrText = "";
            
            try {
                // 下载视频
                tempVideo = downloadVideo(videoUrl, testPath.toString(), videoFileName);
                if (tempVideo == null) {
                    throw new RuntimeException("视频下载失败");
                }
                
                // 提取音频
                tempAudio = new File(testPath.toFile(), audioFileName);
                String ffmpegCmd = String.format("%s -i %s -acodec pcm_s16le -ar 16000 -ac 1 -f wav %s -y",
                        ffmpegPath, tempVideo.getAbsolutePath(), tempAudio.getAbsolutePath());
                Process process = Runtime.getRuntime().exec(ffmpegCmd);
                process.waitFor();
                
                // 语音识别 - 这是快速模式的关键步骤
                log.info("快速模式: 开始语音识别");
                asrText = XfyunSpeedTranscribeService.transcribe(
                    tempAudio.getAbsolutePath(),
                    xunfeiAppId,
                    xunfeiApiKey,
                    xunfeiApiSecret
                );
                log.info("快速模式: 语音识别完成，识别文本: {}", asrText);
                
            } catch (Exception e) {
                log.error("快速模式下语音识别失败", e);
                asrText = ""; // 识别失败时设为空字符串
            } finally {
                // 清理临时文件
                if (tempVideo != null) tempVideo.delete();
                if (tempAudio != null) tempAudio.delete();
            }
            
            // 3. 基于识别出的文本进行AI点评
            com.wwy.dto.InterviewFeedbackRequest req = new com.wwy.dto.InterviewFeedbackRequest();
            req.setQuestion(question);
            
            // 如果识别失败，提供一个特殊提示
            if (asrText == null || asrText.trim().isEmpty()) {
                req.setAnswer("（未能识别到语音内容，请根据问题进行一般性点评）");
            } else {
                req.setAnswer(asrText);
            }
            
            req.setAppendMode(appendMode);
            
            // 调用星火大模型获取基于实际回答的反馈
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.add("userId", userId);
            headers.add("token", token);
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            org.springframework.http.HttpEntity<Object> entity = new org.springframework.http.HttpEntity<>(req, headers);
            org.springframework.http.ResponseEntity<com.wwy.common.Result> feedbackResp =
                    new org.springframework.web.client.RestTemplate().postForEntity(
                        "http://localhost:8080/api/interview/ai-feedback", 
                        entity, 
                        com.wwy.common.Result.class
                    );
            
            Map<String, Object> result = new HashMap<>();
            String comment = "AI反馈生成中...";
            String followup = "";
            
            if (feedbackResp.getBody() != null && feedbackResp.getBody().getData() instanceof java.util.LinkedHashMap) {
                java.util.LinkedHashMap<String, String> feedbackMap = 
                    (java.util.LinkedHashMap<String, String>) feedbackResp.getBody().getData();
                comment = feedbackMap.get("comment") != null ? feedbackMap.get("comment") : comment;
                followup = feedbackMap.get("followup") != null ? feedbackMap.get("followup") : followup;
            }
            
            // 4. 更新答题记录
            answer.setAnswerText(asrText);
            answer.setAiFeedback(comment);
            answer.setAiFollowup(followup);
            answer.setStatus("语音处理完成"); // 标记语音处理已完成，但其他多模态分析还在进行中
            answer.setUpdatedAt(new java.util.Date());
            aiInterviewAnswerService.updateById(answer);
            
            result.put("text", asrText);
            result.put("comment", comment);
            result.put("followup", followup);
            result.put("answerId", answerId); // 确保返回answerId给前端
            
            // 5. 启动异步处理队列处理其他多模态分析
            asyncProcessService.processVideoAsync(videoUrl, question, answerId, sessionId, questionId, appendMode, userId, token);
            
            return Result.success(result);
        } catch (NumberFormatException e) {
            log.error("参数格式错误", e);
            return Result.error("参数格式错误: " + e.getMessage());
        } catch (Exception e) {
            log.error("快速反馈生成失败", e);
            return Result.error("反馈生成失败: " + e.getMessage());
        }
    }
    
    /**
     * 下载视频到临时文件
     */
    private File downloadVideo(String videoUrl, String targetPath, String fileName) {
        try {
            File videoFile = new File(targetPath, fileName);
            
            // 下载视频
            URL url = new URL(videoUrl);
            ReadableByteChannel rbc = Channels.newChannel(url.openStream());
            try (FileOutputStream fos = new FileOutputStream(videoFile)) {
                fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
            }
            
            return videoFile;
        } catch (Exception e) {
            log.error("下载视频失败: " + videoUrl, e);
            return null;
        }
    }

    /**
     * 仅处理多模态分析（表情、姿态等），不执行语音识别和AI点评
     * 用于快速模式的异步处理
     */
    public Result processMultimodalOnly(MultipartFile video,
                                      String question,
                                      Long answerId,
                                      boolean appendMode,
                                      String userId,
                                      String token) {
        try {
            log.info("开始处理多模态分析: answerId={}", answerId);
            
            // 获取当前答案记录
            AiInterviewAnswer answer = aiInterviewAnswerService.getById(answerId);
            if (answer == null) {
                return Result.error("找不到答案记录");
            }
            
            // 1. 获取项目根目录下的test目录
            String projectRoot = System.getProperty("user.dir");
            Path testPath = Paths.get(projectRoot, "src", "main", "resources", "test");
            if (!Files.exists(testPath)) {
                Files.createDirectories(testPath);
            }
    
            // 2. 生成唯一的文件名
            String videoFileName = "video_" + UUID.randomUUID().toString() + ".webm";
            String audioFileName = "audio_" + UUID.randomUUID().toString() + ".wav";
            
            // 3. 保存视频到test目录
            File tempVideo = new File(testPath.toFile(), videoFileName);
            video.transferTo(tempVideo);
            
            // --- 视频处理任务 ---
            Map<String, Object> videoResult = new HashMap<>();
            String frameDir = testPath + "/frames_" + UUID.randomUUID();
            new File(frameDir).mkdirs();
            try {
                String ffmpegFrameCmd = String.format("%s -i %s -vf fps=1 %s/frame_%%03d.jpg", 
                        ffmpegPath, tempVideo.getAbsolutePath(), frameDir);
                Runtime.getRuntime().exec(ffmpegFrameCmd).waitFor();
                File[] frames = new File(frameDir).listFiles();
                List<Map<String, Object>> poseResults = new java.util.ArrayList<>();
                RestTemplate restTemplate = new RestTemplate();
                for (File frame : frames) {
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
                    body.add("frame", new FileSystemResource(frame));
                    org.springframework.http.HttpEntity<MultiValueMap<String, Object>> requestEntity = 
                            new org.springframework.http.HttpEntity<>(body, headers);
                    ResponseEntity<Map> response = 
                            restTemplate.postForEntity(flaskApiUrl + "/analyze_pose", requestEntity, Map.class);
                    poseResults.add(response.getBody());
                }
                
                // --- 肢体分数聚合 ---
                double avgEyeFocus = poseResults.stream()
                        .mapToDouble(r -> r.get("eye_focus") instanceof Number ? 
                                ((Number)r.get("eye_focus")).doubleValue() : 0)
                        .average().orElse(0);
                double avgHandActivity = poseResults.stream()
                        .mapToDouble(r -> r.get("hand_activity") instanceof Number ? 
                                ((Number)r.get("hand_activity")).doubleValue() : 0)
                        .average().orElse(0);
                double avgHandPosition = poseResults.stream()
                        .mapToDouble(r -> r.get("hand_position") instanceof Number ? 
                                ((Number)r.get("hand_position")).doubleValue() : 0)
                        .average().orElse(0);
                double avgHeadTilt = poseResults.stream()
                        .mapToDouble(r -> r.get("head_tilt") instanceof Number ? 
                                ((Number)r.get("head_tilt")).doubleValue() : 0)
                        .average().orElse(0);
                double avgLeanScore = poseResults.stream()
                        .mapToDouble(r -> r.get("lean_score") instanceof Number ? 
                                ((Number)r.get("lean_score")).doubleValue() : 0)
                        .average().orElse(0);
                double avgPostureStraight = poseResults.stream()
                        .mapToDouble(r -> r.get("posture_straight") instanceof Number ? 
                                ((Number)r.get("posture_straight")).doubleValue() : 0)
                        .average().orElse(0);
                double avgShoulderTwist = poseResults.stream()
                        .mapToDouble(r -> r.get("shoulder_twist") instanceof Number ? 
                                ((Number)r.get("shoulder_twist")).doubleValue() : 0)
                        .average().orElse(0);
                double avgHandsVisible = poseResults.stream()
                        .mapToDouble(r -> r.get("hands_visible") instanceof Number ? 
                                ((Number)r.get("hands_visible")).doubleValue() : 0)
                        .average().orElse(0);

                // --- 表情分数聚合 ---
                Map<String, Double> expressionSum = new HashMap<>();
                String[] expressionKeys = new String[]{"happy", "serious", "surprised", "sad", "confused", "neutral"};
                for (String key : expressionKeys) {
                    expressionSum.put(key, 0.0);
                }
                int frameCount = poseResults.size();
                for (Map frame : poseResults) {
                    Map expr = (Map) frame.get("expression");
                    if (expr != null && expr.get("all_scores") instanceof Map) {
                        Map allScores = (Map) expr.get("all_scores");
                        for (String key : expressionKeys) {
                            Object v = allScores.get(key);
                            if (v instanceof Number) {
                                expressionSum.put(key, expressionSum.get(key) + ((Number) v).doubleValue());
                            }
                        }
                    }
                }
                Map<String, Double> expressionAvg = new HashMap<>();
                for (String key : expressionKeys) {
                    expressionAvg.put(key, frameCount > 0 ? expressionSum.get(key) / frameCount : 0.0);
                }

                // --- 返回聚合结果 ---
                Map<String, Object> poseSummary = new HashMap<>();
                poseSummary.put("eye_focus", avgEyeFocus);
                poseSummary.put("hand_activity", avgHandActivity);
                poseSummary.put("hand_position", avgHandPosition);
                poseSummary.put("head_tilt", avgHeadTilt);
                poseSummary.put("lean_score", avgLeanScore);
                poseSummary.put("posture_straight", avgPostureStraight);
                poseSummary.put("shoulder_twist", avgShoulderTwist);
                poseSummary.put("hands_visible", avgHandsVisible);

                videoResult.put("poseSummary", poseSummary);
                videoResult.put("expressionAvg", expressionAvg);
            } catch (Exception e) {
                log.error("视频处理失败", e);
            } finally {
                // 清理帧图片
                File dir = new File(frameDir);
                if (dir.exists() && dir.isDirectory()) {
                    for (File frame : dir.listFiles()) frame.delete();
                    dir.delete();
                }
            }
            
            // --- 音频评测处理 ---
            File tempAudio = new File(testPath.toFile(), audioFileName);
            SpeechEvaluationResult evaluationResult = null;
            try {
                // 提取音频
                String ffmpegCmd = String.format("%s -i %s -acodec pcm_s16le -ar 16000 -ac 1 -f wav %s -y",
                        ffmpegPath, tempVideo.getAbsolutePath(), tempAudio.getAbsolutePath());
                Process process = Runtime.getRuntime().exec(ffmpegCmd);
                process.waitFor();
    
                // 语音评测 (使用现有文本)
                try {
                    evaluationResult = speechEvaluationService
                        .evaluateAudio(tempAudio.getAbsolutePath(), answer.getAnswerText())
                        .get(90, TimeUnit.SECONDS); // 增加超时时间到90秒，与队列处理保持一致
                    
                    log.info("快速模式异步处理 - 语音评测结果: {}", evaluationResult);
                    
                    // 检查评测结果是否有效
                    if (evaluationResult != null) {
                        log.info("语音评测完成，状态: {}", 
                            evaluationResult.getErrorMessage() != null ? "失败: " + evaluationResult.getErrorMessage() : "成功");
                        
                        // 即使评测服务报错，也保存结果用于调试
                        if (evaluationResult.getErrorMessage() != null && !answer.getAnswerText().isEmpty()) {
                            log.warn("语音评测出错但语音识别成功，将继续处理: {}", evaluationResult.getErrorMessage());
                        }
                    }
                } catch (Exception e) {
                    log.error("语音评测失败", e);
                    evaluationResult = new SpeechEvaluationResult();
                    evaluationResult.setErrorMessage("语音评测服务暂时不可用: " + e.getMessage());
                }
            } catch (Exception e) {
                log.error("音频处理失败", e);
            } finally {
                // 清理音频文件
                tempAudio.delete();
            }
            
            // 组装结果
            Map<String, Object> poseSummary = videoResult != null ? 
                    (Map<String, Object>) videoResult.get("poseSummary") : null;
            Map<String, Double> expressionAvg = videoResult != null ? 
                    (Map<String, Double>) videoResult.get("expressionAvg") : null;

            Map<String, Object> result = new HashMap<>();
            result.put("text", answer.getAnswerText());  // 使用已有的文本
            result.put("comment", answer.getAiFeedback()); // 使用已有的点评
            result.put("followup", answer.getAiFollowup()); // 使用已有的跟进问题
            result.put("evaluation", evaluationResult);  // 语音评测结果
            result.put("pose", poseSummary);
            result.put("expression", expressionAvg);
    
            // 清理临时视频文件
            tempVideo.delete();
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("处理失败: " + e.getMessage());
        }
    }
} 