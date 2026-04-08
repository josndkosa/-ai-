package com.wwy.utils.xunfeitest;

import lombok.Data;

@Data
public class OpenResp<T> {
    private int code;
    private String sid;
    private T data;
    private String message;
    @Data
    public static class CreateData {
        private String taskId;
    }
    @Data
    public static class QueryData {
        private String taskId;
        private String taskStatus;
        private String forceRefresh;
        private String calculationCostTime;
        private String fileLength;
        private Object[] lattice;
        private Object[] lattice2;
    }
} 