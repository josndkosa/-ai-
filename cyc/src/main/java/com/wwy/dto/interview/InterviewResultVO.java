package com.wwy.dto.interview;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class InterviewResultVO {
    private Long recordId;
    private Integer totalScore;
    private String overallFeedback;
    private Map<String, Integer> skillScores;
    private List<QuestionResultVO> questionResults;
    private List<String> improvementSuggestions;
} 
 

