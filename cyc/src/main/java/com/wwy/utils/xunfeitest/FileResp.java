package com.wwy.utils.xunfeitest;

import lombok.Data;

@Data
public class FileResp<T> {
    private int code;
    private String sid;
    private T data;
    private String message;

    @Data
    public static class UploadData {
        private String url;
    }

    @Data
    public static class InitData {
        private String upload_id;
    }
} 