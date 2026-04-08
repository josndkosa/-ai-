package com.wwy.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Interview {
    private Long id;
    private Long userId;
    private String type; // technical, behavioral, comprehensive
    private String currentQuestion;
    private String userAnswer;
    private String aiFeedback;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer status; // 0: 进行中, 1: 已完成
} 