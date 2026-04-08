package com.wwy.service;

import com.alibaba.fastjson.JSON;
import com.wwy.common.Result;
import com.wwy.entity.AiInterviewAnswer;
import com.wwy.controller.InterviewController;
import com.wwy.controller.SparkController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
public class AsyncProcessService {

    private static final Logger log = LoggerFactory.getLogger(AsyncProcessService.class);
    
    @Autowired
    private AiInterviewAnswerService answerService;
    
    @Autowired
    private SpeechEvaluationService speechEvaluationService;
    
    @Autowired
    @Lazy
    private InterviewController interviewController;
    
    @Autowired
    private SparkController sparkController;
    
    /**
     * 异步处理视频分析
     */
    @Async("taskExecutor")
    public void processVideoAsync(String videoUrl, String question, Long answerId, Long sessionId, 
                                 Long questionId, boolean appendMode, String userId, String token) {
        log.info("开始异步处理视频: answerId={}, videoUrl={}", answerId, videoUrl);
        
        try {
            // 获取现有答案记录
            AiInterviewAnswer answer = answerService.getById(answerId);
            if (answer == null) {
                log.error("找不到答案记录: answerId={}", answerId);
                return;
            }
            
            // 检查答案状态，如果是"语音处理完成"状态，说明快速模式已经处理了语音识别
            boolean hasText = answer.getStatus() != null && 
                             (answer.getStatus().equals("语音处理完成") || 
                              answer.getStatus().equals("已完成")) &&
                             answer.getAnswerText() != null && 
                             !answer.getAnswerText().isEmpty();
                             
            log.info("异步处理: answerId={}, 当前状态={}, 是否已有文本={}", 
                    answerId, answer.getStatus(), hasText);
            
            // 防止处理重复视频，检查是否有其他记录使用相同URL但不同ID
            if (videoUrl != null && !videoUrl.isEmpty()) {
                List<AiInterviewAnswer> duplicates = answerService.list(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AiInterviewAnswer>()
                        .eq(AiInterviewAnswer::getVideoUrl, videoUrl)
                        .ne(AiInterviewAnswer::getId, answerId)
                );
                
                if (!duplicates.isEmpty()) {
                    log.warn("发现重复视频URL的其他记录: answerId={}, duplicateIds={}", 
                              answerId, 
                              duplicates.stream()
                                  .map(AiInterviewAnswer::getId)
                                  .map(String::valueOf)
                                  .collect(java.util.stream.Collectors.joining(",")));
                }
            }
            
            // 1. 下载视频
            File videoFile = downloadVideo(videoUrl);
            if (videoFile == null) {
                updateAnswerStatus(answerId, "处理失败", "视频下载失败");
                return;
            }
            
            // 2. 转换成MultipartFile
            MultipartFile multipartFile = convertToMultipartFile(videoFile);
            
            // 3. 调用原有处理逻辑但捕获异常
            Result result = null;
            try {
                if (hasText) {
                    // 如果已经有文本识别结果，则只处理多模态分析
                    log.info("使用现有文本进行多模态分析: answerId={}, text={}", answerId, answer.getAnswerText());
                    result = interviewController.processMultimodalOnly(multipartFile, question, answerId, appendMode, userId, token);
                } else {
                    // 否则调用完整处理流程
                    log.info("执行完整处理流程: answerId={}", answerId);
                    result = interviewController.uploadVideo(multipartFile, question, appendMode, userId, token);
                }
            } catch (Exception e) {
                log.error("视频处理失败: " + e.getMessage(), e);
                updateAnswerStatus(answerId, "处理失败", e.getMessage());
                videoFile.delete();
                return;
            }
            
            // 4. 处理成功，更新答案
            if (result != null && result.getCode() == 0 && result.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result.getData();
                
                answer = answerService.getById(answerId); // 重新获取，防止状态已被更新
                if (answer != null) {
                    // 如果快速模式已经处理了文本和反馈，则只更新多模态分析结果
                    if (!hasText) {
                        answer.setAnswerText((String) data.get("text"));
                        answer.setAiFeedback((String) data.get("comment"));
                        answer.setAiFollowup((String) data.get("followup"));
                    }
                    
                    // 更新多模态分析结果
                    answer.setPoseJson(data.get("pose") != null ? 
                            JSON.toJSONString(data.get("pose")) : null);
                    answer.setExpressionJson(data.get("expression") != null ? 
                            JSON.toJSONString(data.get("expression")) : null);
                    
                    // 处理评测结果，即使有错误也保存，便于查看
                    if (data.get("evaluation") != null) {
                        Object evalObj = data.get("evaluation");
                        try {
                            // 将评测结果转为JSON存储
                            String evaluationJson = JSON.toJSONString(evalObj);
                            log.info("快速模式: 评测结果JSON: {}", evaluationJson);
                            
                            // 检查是否包含错误信息
                            if (evaluationJson.contains("errorMessage")) {
                                log.warn("快速模式: 评测服务返回错误: {}", evaluationJson);
                                // 仍然保存JSON，但记录错误
                                answer.setEvaluationJson(evaluationJson);
                                answer.setErrorMessage("语音评测服务返回错误，但流程已继续");
                            } else {
                                // 正常保存评测结果
                                answer.setEvaluationJson(evaluationJson);
                                log.info("快速模式: 成功保存评测结果: answerId={}", answerId);
                            }
                        } catch (Exception e) {
                            log.error("快速模式: 评测结果解析失败: {}", e.getMessage(), e);
                            // 保存原始对象，尝试最大程度保留信息
                            answer.setEvaluationJson(JSON.toJSONString(evalObj));
                            answer.setErrorMessage("评测结果解析异常: " + e.getMessage());
                        }
                    } else {
                        log.warn("快速模式: 没有评测结果数据: answerId={}", answerId);
                        answer.setEvaluationJson("{}");
                        answer.setErrorMessage("未获取到评测结果");
                    }
                    
                    answer.setStatus("已完成");
                    answer.setUpdatedAt(new Date());
                    answerService.updateById(answer);
                    
                    log.info("异步视频处理完成: answerId={}", answerId);
                }
            } else {
                updateAnswerStatus(answerId, "处理失败", "处理结果无效");
            }
            
            // 清理临时文件
            videoFile.delete();
            
        } catch (Exception e) {
            log.error("异步视频处理异常", e);
            updateAnswerStatus(answerId, "处理失败", e.getMessage());
        }
    }
    
    /**
     * 更新答案状态
     */
    private void updateAnswerStatus(Long answerId, String status, String errorMessage) {
        try {
            AiInterviewAnswer answer = answerService.getById(answerId);
            if (answer != null) {
                answer.setStatus(status);
                answer.setErrorMessage(errorMessage);
                answer.setUpdatedAt(new Date());
                answerService.updateById(answer);
            }
        } catch (Exception e) {
            log.error("更新答案状态失败: answerId=" + answerId, e);
        }
    }
    
    /**
     * 下载视频到临时文件
     */
    private File downloadVideo(String videoUrl) {
        try {
            // 获取项目根目录下的temp目录
            String projectRoot = System.getProperty("user.dir");
            Path tempPath = Paths.get(projectRoot, "src", "main", "resources", "temp");
            if (!Files.exists(tempPath)) {
                Files.createDirectories(tempPath);
            }
            
            // 生成唯一的文件名
            String videoFileName = "async_" + UUID.randomUUID().toString() + ".webm";
            File videoFile = new File(tempPath.toFile(), videoFileName);
            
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
     * 将File转换为MultipartFile以便复用现有处理逻辑
     */
    private MultipartFile convertToMultipartFile(final File file) {
        return new MultipartFile() {
            @Override
            public String getName() {
                return "video";
            }

            @Override
            public String getOriginalFilename() {
                return file.getName();
            }

            @Override
            public String getContentType() {
                return "video/webm";
            }

            @Override
            public boolean isEmpty() {
                return file.length() == 0;
            }

            @Override
            public long getSize() {
                return file.length();
            }

            @Override
            public byte[] getBytes() throws IOException {
                return Files.readAllBytes(file.toPath());
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return new FileInputStream(file);
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {
                Files.copy(file.toPath(), dest.toPath());
            }
        };
    }
} 