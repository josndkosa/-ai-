package com.wwy.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Collect {
    private Long id;
    private Long userId;
    private Long bookId;
    private Long createBy;
    private LocalDateTime createDate;
    private Long updateBy;
    private LocalDateTime updateDate;
    private String remarks;
    private String delFlag;
    
    // 添加书籍相关属性
    private String bookName;
    private String author;
    private String publisher;
    private String publicationDateStr;
    private String description;
    private String photo;
} 
