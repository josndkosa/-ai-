package com.wwy.dto.interview;

import lombok.Data;

@Data
public class InterviewStartVO {
    private Long interviewId;
    private Integer totalQuestions;
    private String interviewType;
    private String description;
} 
 

