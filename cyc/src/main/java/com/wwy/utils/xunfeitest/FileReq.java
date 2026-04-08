package com.wwy.utils.xunfeitest;

import lombok.Builder;
import lombok.Data;

public interface FileReq {
    @Data
    @Builder
    class Upload {
        private String requestId;
        private String appId;
        private String cloudId;
        private String fileName;
        private byte[] data;
    }
    @Data
    @Builder
    class Init {
        private String requestId;
        private String appId;
        private String cloudId;
    }
    @Data
    @Builder
    class PartUpload {
        private String requestId;
        private String appId;
        private String uploadId;
        private int sliceId;
        private byte[] data;
    }
    @Data
    @Builder
    class Cancel {
        private String requestId;
        private String appId;
        private String uploadId;
    }
    @Data
    @Builder
    class Complete {
        private String requestId;
        private String appId;
        private String uploadId;
    }
} 