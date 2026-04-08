package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.dto.CodeExecuteRequest;
import com.wwy.dto.CodeExecuteResponse;
import com.wwy.service.CodeExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/code")
public class CodeController {

    @Autowired
    private CodeExecutionService codeExecutionService;

    @PostMapping("/execute")
    public Result<CodeExecuteResponse> executeCode(@RequestBody CodeExecuteRequest request) {
        try {
            CodeExecuteResponse response = codeExecutionService.executeCode(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("代码执行失败: " + e.getMessage());
        }
    }

    @PostMapping("/input")
    public Result<CodeExecuteResponse> sendInput(@RequestBody Map<String, String> request) {
        try {
            String executionId = request.get("executionId");
            String input = request.get("input");
            
            if (executionId == null || input == null) {
                return Result.error("缺少必要参数");
            }

            CodeExecuteResponse response = codeExecutionService.sendInput(executionId, input);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("输入处理失败: " + e.getMessage());
        }
    }

    @GetMapping("/languages")
    public Result<Object> getSupportedLanguages() {
        return Result.success(codeExecutionService.getSupportedLanguages());
    }
} 