package com.wwy.dto.interview;

import lombok.Data;

@Data
public class InterviewStartDTO {
    private String scenarioType;  // 面试场景类型
    private String position;      // 面试岗位
    private String difficulty;    // 难度级别
} 
 
