package com.wwy.dto.interview;

import lombok.Data;

@Data
public class AnswerVO {
    private Long answerId;
    private Long questionId;
    private String content;
    private Integer timeSpent; // 单位：秒
    private String feedback;
    private Integer score;
} 
 