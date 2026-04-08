package com.wwy.dto;

import lombok.Data;

/**
 * AI内容优化请求DTO
 */
@Data
public class AiOptimizeRequest {
    /**
     * 需要优化的内容
     */
    private String content;
    
    /**
     * 内容的区域类型
     * 例如：profile, education, work, project, skill, custom
     */
    private String section;
} 