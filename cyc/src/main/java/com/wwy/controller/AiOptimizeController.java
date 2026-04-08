package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.dto.AiOptimizeRequest;
import com.wwy.dto.AiOptimizeResponse;
import com.wwy.utils.SparkManager;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * AI内容优化控制器
 * 处理用户请求AI优化富文本内容的请求
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiOptimizeController {

    @Resource
    private SparkManager sparkManager;

    /**
     * 处理AI优化请求
     * @param request 包含要优化的内容和区域类型
     * @param userId 用户ID
     * @return 优化后的内容
     */
    @PostMapping("/optimize")
    public Result optimize(@RequestBody AiOptimizeRequest request, @RequestHeader("userId") String userId) {
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return Result.error("内容不能为空");
        }

        // 根据不同的区域类型构造优化提示
        String prompt = getOptimizePrompt(request.getSection(), request.getContent());
        
        // 发送到星火AI获取优化内容
        String aiResponse = sparkManager.sendMesToAIUseXingHuo(prompt, userId);
        
        // 构造响应对象
        AiOptimizeResponse response = new AiOptimizeResponse();
        response.setOptimizedContent(aiResponse);
        
        return Result.success(response);
    }
    
    /**
     * 处理自定义优化请求
     * @param request 包含原始内容、自定义提示和区域类型
     * @param userId 用户ID
     * @return 根据自定义要求优化后的内容
     */
    @PostMapping("/customize-optimize")
    public Result customizeOptimize(@RequestBody Map<String, String> request, @RequestHeader("userId") String userId) {
        String content = request.get("content");
        String customPrompt = request.get("customPrompt");
        String section = request.get("section");
        
        if (content == null || content.trim().isEmpty()) {
            return Result.error("内容不能为空");
        }
        
        if (customPrompt == null || customPrompt.trim().isEmpty()) {
            return Result.error("自定义优化要求不能为空");
        }
        
        // 构造自定义优化提示
        String prompt = String.format(
            "请优化以下内容，满足用户的特定要求：\n" +
            "用户需求：%s\n\n" +
            "原始内容：\n%s\n\n" +
            "请直接返回优化后的内容，不要添加额外的解释或评论。",
            customPrompt, content
        );
        
        // 发送到星火AI获取优化内容
        String aiResponse = sparkManager.sendMesToAIUseXingHuo(prompt, userId);
        
        // 构造响应对象
        Map<String, String> response = new HashMap<>();
        response.put("optimizedContent", aiResponse);
        
        return Result.success(response);
    }
    
    /**
     * 根据不同的区域类型构造优化提示
     * @param section 区域类型
     * @param content 原始内容
     * @return 优化提示文本
     */
    private String getOptimizePrompt(String section, String content) {
        String basePrompt = "请作为专业的%s内容优化专家，优化以下内容，使其更加专业、清晰和有吸引力：\n\n%s\n\n请直接返回优化后的内容，不要添加额外的解释或评论。";
        
        Map<String, String> sectionExpertise = new HashMap<>();
        sectionExpertise.put("profile", "简历自我评价");
        sectionExpertise.put("education", "教育经历描述");
        sectionExpertise.put("work", "工作经历描述");
        sectionExpertise.put("project", "项目经历描述");
        sectionExpertise.put("skill", "技能描述");
        sectionExpertise.put("custom", "个人简历");
        
        String expertise = sectionExpertise.getOrDefault(section, "内容");
        
        return String.format(basePrompt, expertise, content);
    }
} 