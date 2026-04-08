package com.wwy.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class CodeExecuteResponse {
    private boolean success;
    private String output;
    private String error;
    private long executionTime;
    private String memoryUsage;
    private boolean requiresInput;
    private String executionId;
} 