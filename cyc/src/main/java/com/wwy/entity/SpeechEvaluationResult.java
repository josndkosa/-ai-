package com.wwy.entity;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SpeechEvaluationResult {
    private String asrText;            // 语音识别文本
    private Map<String, Double> scores; // 各维度评分
    private List<String> feedback;     // 详细反馈
    private String errorMessage;       // 错误信息（如果有）
    
    // 具体评分项
    private double totalScore;         // 总分
    private double pronunciationScore; // 发音得分
    private double fluencyScore;       // 流畅度得分
    private double integrityScore;     // 完整度得分
    private double rhythmScore;        // 韵律得分
}
