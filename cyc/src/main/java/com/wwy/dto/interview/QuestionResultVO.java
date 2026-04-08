package com.wwy.dto.interview;

import lombok.Data;
import java.util.List;

@Data
public class QuestionResultVO {
    private Long questionId;
    private String question;
    private String answer;
    private Integer score;
    private String feedback;
    private List<String> keywords;
    private List<String> missingPoints;
} 
 
