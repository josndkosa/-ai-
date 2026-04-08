package com.wwy.dto.interview;

import lombok.Data;

@Data
public class QuestionVO {
    private Long questionId;
    private String content;
    private String type;
    private Integer difficulty;
    private String category;
    private String hint;
    private Integer timeLimit; // 单位：秒
    private String[] keywords;
    private String[] expectedPoints; // 期望回答要点
} 
 
