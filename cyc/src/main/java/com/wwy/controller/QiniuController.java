package com.wwy.controller;

import com.qiniu.util.Auth;
import com.wwy.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/qiniu")
@CrossOrigin(origins = "*")
public class QiniuController {
    private static final Logger logger = LoggerFactory.getLogger(QiniuController.class);

    // 七牛云配置
    private static final String ACCESS_KEY = "xx7oH4YLQ595GltQj3VvZ-zBt9oI7X7i_qLu51Nk";
    private static final String SECRET_KEY = "WqQ54ibVDC4L9tzIKKDGPPX9rsV5Bq-y6GG8n3RB";
    private static final String BUCKET = "ai213";
    private static final String DOMAIN = "http://file.wangweiye.top";

    /**
     * 获取七牛云上传凭证（通用接口）
     * @return 上传凭证和域名信息
     */
    @GetMapping("/upload-token")
    public Result getUploadToken() {
        try {
            Auth auth = Auth.create(ACCESS_KEY, SECRET_KEY);
            String uploadToken = auth.uploadToken(BUCKET, null, 3600, null);
            
            Map<String, String> result = new HashMap<>();
            result.put("uploadToken", uploadToken);
            result.put("bucket", BUCKET);
            result.put("domain", DOMAIN);
            
            return Result.success(result);
        } catch (Exception e) {
            logger.error("获取七牛云上传凭证失败", e);
            return Result.error("获取上传凭证失败: " + e.getMessage());
        }
    }
} 