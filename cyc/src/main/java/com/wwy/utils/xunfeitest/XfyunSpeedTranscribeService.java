package com.wwy.utils.xunfeitest;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import okhttp3.OkHttpClient;
import org.apache.commons.io.IOUtils;
import java.io.File;
import java.io.FileInputStream;
import com.wwy.utils.xunfeitest.FileCaller;
import com.wwy.utils.xunfeitest.FileReq;
import com.wwy.utils.xunfeitest.FileResp;
import com.wwy.utils.xunfeitest.OpenCaller;
import com.wwy.utils.xunfeitest.OpenReq;
import com.wwy.utils.xunfeitest.OpenResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class XfyunSpeedTranscribeService {
    private static final Logger logger = LoggerFactory.getLogger(XfyunSpeedTranscribeService.class);
    private static final int MAX_QUERY_RETRIES = 40;  // 增加最大查询重试次数
    private static final int QUERY_INTERVAL_MS = 1500; // 查询间隔减少到1.5秒
    
    // 新的讯飞语音识别配置
    private static final String NEW_APP_ID = "12f67bcf";
    private static final String NEW_API_KEY = "5f5957ba6fa60a163d75f4fe2276a56c";
    private static final String NEW_API_SECRET = "ODhjZDhmMzZkMjg1YmQ1YmFkZjcwNWU1";

    public static String transcribe(String audioPath, String appId, String apiKey, String apiSecret) throws Exception {
        // 使用新的配置，忽略传入的参数
        appId = NEW_APP_ID;
        apiKey = NEW_API_KEY;
        apiSecret = NEW_API_SECRET;
        
        File audio = new File(audioPath);
        logger.info("开始处理音频文件: {}, 大小: {} bytes", audioPath, audio.length());
        
        byte[] audioData;
        try (FileInputStream fis = new FileInputStream(audio)) {
            audioData = IOUtils.toByteArray(fis);
            logger.info("音频文件读取完成，数据大小: {} bytes", audioData.length);
        }

        // 使用单例HTTP客户端
        OkHttpClient client = HttpClientSingleton.getInstance();
        
        // 构建文件上传调用器
        FileCaller fileCaller = FileCaller.builder()
                .apiKey(apiKey)
                .apiSecret(apiSecret)
                .client(client)
                .ulrPrefix("https://upload-ost-api.xfyun.cn/file")
                .build();

        logger.info("开始上传音频文件...");
        
        // 上传文件，添加重试逻辑
        FileResp<FileResp.UploadData> uploadResp = null;
        int uploadRetries = 0;
        while (uploadRetries < 3) {
            try {
                uploadResp = fileCaller.fileUpload(FileReq.Upload.builder()
                        .appId(appId)
                        .fileName(audio.getName())
                        .requestId(String.valueOf(System.currentTimeMillis()))
                        .data(audioData)
                        .build());
                break;
            } catch (Exception e) {
                uploadRetries++;
                if (uploadRetries >= 3) {
                    logger.error("上传音频文件失败，已达到最大重试次数", e);
                    throw new RuntimeException("上传音频文件失败: " + e.getMessage(), e);
                }
                logger.warn("上传音频文件失败，准备第{}次重试: {}", uploadRetries, e.getMessage());
                Thread.sleep(1000 * uploadRetries);
            }
        }
        
        logger.info("音频文件上传完成，响应: {}", JSON.toJSONString(uploadResp));

        JSONObject jsonObjectUploadRespOrCompleteResp = JSON.parseObject(JSON.toJSONString(uploadResp.getData()));
        String audioUrl = jsonObjectUploadRespOrCompleteResp.get("url").toString();
        logger.info("获取到音频URL: {}", audioUrl);

        // 构建API调用器，使用相同的HTTP客户端
        OpenCaller openCaller = OpenCaller.builder()
                .apiKey(apiKey)
                .apiSecret(apiSecret)
                .client(client)
                .ulrPrefix("https://ost-api.xfyun.cn/v2")
                .build();

        String requestId = String.valueOf(System.currentTimeMillis());
        logger.info("开始创建识别任务，requestId: {}", requestId);
        
        // 创建任务，已在OpenCaller中增加重试逻辑
        OpenResp createResp = openCaller.create(OpenReq.Create.builder()
                .common(OpenReq.Common.builder().app_id(appId).build())
                .business(OpenReq.Business.builder()
                        .request_id(requestId)
                        .accent("mandarin")
                        .language("zh_cn")
                        .domain("pro_ost_ed")
                        .build())
                .data(OpenReq.Data.builder()
                        .audio_url(audioUrl)
                        .encoding("raw")
                        .format("audio/L16;rate=16000")
                        .audio_src("http")
                        .build())
                .build());
        
        logger.info("创建识别任务完成，响应: {}", JSON.toJSONString(createResp));

        JSONObject jsonObjectCreateResp = JSON.parseObject(JSON.toJSONString(createResp.getData()));
        String taskId = jsonObjectCreateResp.get("task_id").toString();
        logger.info("获取到任务ID: {}", taskId);

        // 等待任务完成，增加重试次数和恢复能力
        int retryCount = 0;
        int consecutiveErrors = 0;
        final int maxConsecutiveErrors = 5;
        
        while (retryCount < MAX_QUERY_RETRIES) {
            try {
                logger.info("第{}次查询任务状态...", retryCount + 1);
                OpenResp queryResp = openCaller.query(OpenReq.Query.builder()
                        .common(OpenReq.Common.builder().app_id(appId).build())
                        .business(OpenReq.QueryBusiness.builder().task_id(taskId).build())
                        .build());

                // 重置连续错误计数
                consecutiveErrors = 0;
                
                JSONObject jsonObjectQueryResp = JSON.parseObject(JSON.toJSONString(queryResp.getData()));
                String taskStatus = jsonObjectQueryResp.getString("task_status");
                
                if ("5".equals(taskStatus)) {
                    logger.error("任务已被取消，任务ID: {}", taskId);
                    throw new RuntimeException("任务已取消，任务ID: " + taskId);
                } else if ("3".equals(taskStatus) || "4".equals(taskStatus)) {
                    // 检查是否有结果
                    if (jsonObjectQueryResp.containsKey("result")) {
                        logger.info("获取到识别结果，任务ID: {}", taskId);
                        
                        // 提取文本
                        StringBuilder text = new StringBuilder();
                        JSONObject result = jsonObjectQueryResp.getJSONObject("result");
                        if (result != null && result.containsKey("lattice")) {
                            for (Object latticeObj : result.getJSONArray("lattice")) {
                                JSONObject lattice = (JSONObject) latticeObj;
                                JSONObject json1best = lattice.getJSONObject("json_1best");
                                if (json1best != null) {
                                    JSONObject st = json1best.getJSONObject("st");
                                    if (st != null && st.containsKey("rt")) {
                                        for (Object rtObj : st.getJSONArray("rt")) {
                                            JSONObject rt = (JSONObject) rtObj;
                                            if (rt.containsKey("ws")) {
                                                for (Object wsObj : rt.getJSONArray("ws")) {
                                                    JSONObject ws = (JSONObject) wsObj;
                                                    if (ws.containsKey("cw")) {
                                                        JSONObject cw = ws.getJSONArray("cw").getJSONObject(0);
                                                        if (cw.containsKey("w")) {
                                                            String word = cw.getString("w");
                                                            if (!word.trim().isEmpty()) {
                                                                text.append(word);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        String recognizedText = text.toString();
                        if (recognizedText.isEmpty()) {
                            logger.warn("识别结果为空文本，可能没有检测到语音，返回空字符串");
                            return "";
                        }
                        logger.info("提取到的文本: {}", recognizedText);
                        return recognizedText;
                    } else {
                        logger.warn("任务完成但没有结果，等待重试");
                        Thread.sleep(QUERY_INTERVAL_MS);
                        retryCount++;
                    }
                } else if ("2".equals(taskStatus)) {
                    // 任务处理中，继续等待
                    logger.info("任务处理中，状态码: {}", taskStatus);
                    Thread.sleep(QUERY_INTERVAL_MS);
                    retryCount++;
                } else {
                    // 其他状态
                    logger.info("任务状态: {}, 完整响应: {}", taskStatus, JSON.toJSONString(queryResp));
                    Thread.sleep(QUERY_INTERVAL_MS);
                    retryCount++;
                }
            } catch (Exception e) {
                consecutiveErrors++;
                // 使用更智能的异常处理策略
                if (e.getMessage() != null && e.getMessage().contains("closed")) {
                    logger.warn("遇到流关闭错误，准备重试", e);
                    // 减少重试间隔以加快处理
                    Thread.sleep(500);
                    retryCount++;
                } else if (consecutiveErrors >= maxConsecutiveErrors) {
                    // 如果连续错误过多，抛出异常
                    logger.error("连续{}次查询任务状态失败", consecutiveErrors, e);
                    throw new RuntimeException("连续多次查询失败，可能网络不稳定或服务异常: " + e.getMessage(), e);
                } else {
                    logger.warn("查询任务状态时发生异常，准备重试: {}", e.getMessage());
                    Thread.sleep(1000 * Math.min(consecutiveErrors, 3));  // 指数退避，最多等待3秒
                    retryCount++;
                }
            }
        }
        
        // 超过最大重试次数
        logger.error("语音识别超时，已尝试{}次查询", MAX_QUERY_RETRIES);
        throw new RuntimeException("语音识别超时，请检查网络连接和讯飞API服务状态");
    }
}