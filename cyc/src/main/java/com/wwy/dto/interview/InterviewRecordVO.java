package com.wwy.dto.interview;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class InterviewRecordVO {
    private Long recordId;
    private Long userId;
    private String type;
    private String status;
    private String startTime;
    private String endTime;
    private Integer totalScore;
    private String feedback;
    private List<QuestionVO> questions;
    private List<AnswerVO> answers;
    private Map<String, Double> skillAnalysis;
} 
 

