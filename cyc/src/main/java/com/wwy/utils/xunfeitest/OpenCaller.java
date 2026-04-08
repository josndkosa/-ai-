package com.wwy.utils.xunfeitest;

import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Data;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@Data
@Builder
public class OpenCaller {
    private static final Logger logger = LoggerFactory.getLogger(OpenCaller.class);
    private static final int MAX_RETRIES = 3;
    
    private String ulrPrefix;
    private String apiKey;
    private String apiSecret;
    private OkHttpClient client;

    public OpenResp create(OpenReq.Create req) {
        if (client == null) {
            client = HttpClientSingleton.getInstance();
        }
        
            String reqUrl = ulrPrefix + "/ost/pro_create";
        int retryCount = 0;
        
        while (retryCount <= MAX_RETRIES) {
            try {
                logger.debug("发起创建任务请求，第{}次尝试", retryCount + 1);
                RequestBody requestBody = RequestBody.create(
                    MediaType.parse("application/json;charset=utf-8"), 
                    JSON.toJSONString(req)
                );
                
            Authentication.AUthResult result = Authentication.auth(Authentication.AuthParam.builder()
                        .apiKey(apiKey).apiSecret(apiSecret)
                        .method(Authentication.Method.POST).reqUrl(reqUrl).build());
                        
                Request request = new Request.Builder().url(reqUrl)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Date", result.getDate())
                        .addHeader("Digest", result.getDigest())
                        .addHeader("Authorization", result.getAuthorization())
                        .post(requestBody).build();
                        
                try (Response resp = client.newCall(request).execute()) {
            if (resp.code() != 200) {
                        logger.warn("请求失败，状态码: {}", resp.code());
            }
                    
                    if (resp.body() != null) {
            return JSON.parseObject(resp.body().bytes(), OpenResp.class);
                    } else {
                        throw new RuntimeException("响应体为空");
                    }
                }
            } catch (IOException e) {
                retryCount++;
                if (retryCount <= MAX_RETRIES) {
                    logger.warn("请求失败，准备第{}次重试: {}", retryCount, e.getMessage());
                    try {
                        // 指数退避策略
                        Thread.sleep(1000 * retryCount);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(ie);
                    }
                } else {
                    logger.error("创建任务请求失败，已达到最大重试次数", e);
                    throw new RuntimeException("创建任务请求失败", e);
                }
        } catch (Exception ex) {
                logger.error("创建任务请求异常", ex);
            throw new RuntimeException(ex);
        }
        }
        
        throw new RuntimeException("无法创建任务，请检查网络连接和API配置");
    }

    public OpenResp query(OpenReq.Query req) {
        if (client == null) {
            client = HttpClientSingleton.getInstance();
        }
        
            String reqUrl = ulrPrefix + "/ost/query";
        int retryCount = 0;
        
        while (retryCount <= MAX_RETRIES) {
            try {
                logger.debug("发起查询任务请求，第{}次尝试", retryCount + 1);
                RequestBody requestBody = RequestBody.create(
                    MediaType.parse("application/json;charset=utf-8"), 
                    JSON.toJSONString(req)
                );
                
            Authentication.AUthResult result = Authentication.auth(Authentication.AuthParam.builder()
                        .apiKey(apiKey).apiSecret(apiSecret)
                        .method(Authentication.Method.POST).reqUrl(reqUrl).build());
                        
                Request request = new Request.Builder().url(reqUrl)
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Date", result.getDate())
                        .addHeader("Digest", result.getDigest())
                        .addHeader("Authorization", result.getAuthorization())
                        .post(requestBody).build();
                        
                try (Response resp = client.newCall(request).execute()) {
            if (resp.code() != 200) {
                        logger.warn("请求失败，状态码: {}", resp.code());
                    }
                    
                    if (resp.body() != null) {
                        String responseBody = new String(resp.body().bytes());
                        logger.debug("查询响应: {}", responseBody);
                        return JSON.parseObject(responseBody, OpenResp.class);
                    } else {
                        throw new RuntimeException("响应体为空");
            }
                }
            } catch (IOException e) {
                retryCount++;
                if (retryCount <= MAX_RETRIES) {
                    logger.warn("请求失败，准备第{}次重试: {}", retryCount, e.getMessage());
                    try {
                        // 指数退避策略
                        Thread.sleep(1000 * retryCount);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(ie);
                    }
                } else {
                    logger.error("查询任务请求失败，已达到最大重试次数", e);
                    throw new RuntimeException("查询任务请求失败", e);
                }
        } catch (Exception ex) {
                logger.error("查询任务请求异常", ex);
            throw new RuntimeException(ex);
        }
        }
        
        throw new RuntimeException("无法查询任务，请检查网络连接和API配置");
    }
} 