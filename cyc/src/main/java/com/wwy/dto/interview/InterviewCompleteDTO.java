package com.wwy.dto.interview;

import lombok.Data;
import java.util.List;

@Data
public class InterviewCompleteDTO {
    private Long interviewId;
    private List<AnswerSubmitDTO> answers;
    private String feedback;
    private Integer totalScore;
} 
 