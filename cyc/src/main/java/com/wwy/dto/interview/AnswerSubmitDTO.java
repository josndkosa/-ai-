package com.wwy.dto.interview;

import lombok.Data;

@Data
public class AnswerSubmitDTO {
    private Long questionId;
    private String content;
    private Integer timeSpent;
} 
 