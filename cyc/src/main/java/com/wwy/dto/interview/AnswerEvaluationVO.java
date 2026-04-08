package com.wwy.dto.interview;

import lombok.Data;
import java.util.List;

@Data
public class AnswerEvaluationVO {
    private Integer score;
    private String feedback;
    private List<String> missingPoints;
    private List<String> matchedKeywords;
    private Boolean isLastQuestion;
} 
 

