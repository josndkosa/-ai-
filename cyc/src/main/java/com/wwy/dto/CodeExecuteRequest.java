package com.wwy.dto;

import com.wwy.enums.ProgramLanguage;
import lombok.Data;

@Data
public class CodeExecuteRequest {
    private String code;
    private ProgramLanguage language;
    private String input;  // 标准输入
} 