package com.wwy.dto;

import lombok.Data;

@Data
public class AnswerSubmitDTO {
    private Long questionId;
    private Long interviewId;
    private String answer;
    private Integer timeSpent;  // 回答用时（秒）
} 