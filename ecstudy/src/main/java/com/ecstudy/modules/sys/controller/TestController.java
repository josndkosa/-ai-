package com.ecstudy.modules.sys.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 测试控制器
 */
@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = {"http://localhost:8080", "http://127.0.0.1:8080", "http://localhost:3000", "http://127.0.0.1:3000", "*"}, 
             allowedHeaders = "*", 
             methods = {org.springframework.web.bind.annotation.RequestMethod.GET, org.springframework.web.bind.annotation.RequestMethod.POST})
public class TestController {
    
    private static final Logger log = LoggerFactory.getLogger(TestController.class);
    
    @GetMapping("/ping")
    public Map<String, Object> ping(HttpServletRequest request) {
        log.info("测试接口被调用: /api/test/ping");
        
        // 记录请求头信息，便于调试
        logRequestDetails(request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "API正常工作");
        response.put("timestamp", System.currentTimeMillis());
        
        log.info("测试接口响应: {}", response);
        return response;
    }
    
    /**
     * 记录请求详细信息，用于调试
     */
    private void logRequestDetails(HttpServletRequest request) {
        log.info("请求方法: {}", request.getMethod());
        log.info("请求URL: {}", request.getRequestURL());
        log.info("远程地址: {}", request.getRemoteAddr());
        
        log.info("请求头信息:");
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            log.info("  {} = {}", headerName, request.getHeader(headerName));
        }
    }
} 