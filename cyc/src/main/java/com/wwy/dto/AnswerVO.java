package com.wwy.dto;

import lombok.Data;
import java.util.List;

@Data
public class AnswerVO {
    private Long questionId;
    private String answer;
    private Integer score;
    private String feedback;
    private List<String> keywords;
    private List<String> suggestions;
} 