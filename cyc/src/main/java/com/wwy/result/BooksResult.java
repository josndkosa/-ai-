package com.wwy.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 书籍名称信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BooksResult {
    /**
     * 书的id
     */
    private Long id;

    /**
     * 书名
     */
    private String bookName;

    /**
     * 作者
     */
    private String author;

    /**
     * 出版日期
     */
    private String publicationDateStr;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * 书的简介
     */
    private String description;
}
