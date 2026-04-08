package com.wwy.service;

import com.wwy.dto.CodeExecuteRequest;
import com.wwy.dto.CodeExecuteResponse;
import java.util.List;
import java.util.Map;

public interface CodeExecutionService {
    CodeExecuteResponse executeCode(CodeExecuteRequest request);
    CodeExecuteResponse sendInput(String executionId, String input);
    List<Map<String, String>> getSupportedLanguages();
} 