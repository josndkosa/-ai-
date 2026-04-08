package com.wwy.utils.xunfeitest;

import okhttp3.OkHttpClient;

import java.util.concurrent.TimeUnit;

/**
 * OkHttpClient单例管理类
 * 统一管理HTTP连接，配置合理的超时时间和连接池
 */
public class HttpClientSingleton {
    private static volatile OkHttpClient instance;
    
    private HttpClientSingleton() {}
    
    public static OkHttpClient getInstance() {
        if (instance == null) {
            synchronized (HttpClientSingleton.class) {
                if (instance == null) {
                    instance = new OkHttpClient.Builder()
                            .connectTimeout(30, TimeUnit.SECONDS)  // 连接超时
                            .writeTimeout(30, TimeUnit.SECONDS)    // 写入超时
                            .readTimeout(60, TimeUnit.SECONDS)     // 读取超时，讯飞API需要更长的处理时间
                            .retryOnConnectionFailure(true)        // 自动重试
                            .connectionPool(new okhttp3.ConnectionPool(5, 5, TimeUnit.MINUTES)) // 连接池配置
                            .build();
                }
            }
        }
        return instance;
    }
} 