package com.wwy.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 书章节信息表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TbChapters {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 书籍ID
     */
    private Long bookId;

    /**
     * 章节
     */
    private String chapters;

    /**
     * 章节标题
     */
    private String chaptersTitle;

    /**
     * 正文内容
     */
    private String body;
}
