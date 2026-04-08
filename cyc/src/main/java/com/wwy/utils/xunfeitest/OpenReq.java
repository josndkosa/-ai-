package com.wwy.utils.xunfeitest;

import lombok.Builder;

public interface OpenReq {
    @lombok.Data
    @Builder
    class Create {
        private Common common;
        private Business business;
        private Data data;
    }
    @lombok.Data
    @Builder
    class Query {
        private Common common;
        private QueryBusiness business;
    }
    @lombok.Data
    @Builder
    class Common {
        private String app_id;
    }
    @lombok.Data
    @Builder
    class Business {
        private String request_id;
        private String language;
        private String accent;
        private String domain;
    }
    @lombok.Data
    @Builder
    class Data {
        private String audio_url;
        private String audio_src;
        private String format;
        private String encoding;
    }
    @lombok.Data
    @Builder
    class QueryBusiness {
        private String task_id;
    }
} 