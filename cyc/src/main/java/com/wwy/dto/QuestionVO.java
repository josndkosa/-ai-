package com.wwy.dto;

import lombok.Data;

@Data
public class QuestionVO {
    private Long id;
    private String content;
    private String type;
    private String category;
    private String difficulty;
    private Integer timeLimit;
    private String tips;
} 