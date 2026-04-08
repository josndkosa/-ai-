package com.wwy.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 书籍名称信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TbBooks {
    /**
     * 书的id
     */
    private Long id;

    /**
     * 书名
     */
    private String bookName;

    /**
     * 封面图
     */
    private String photo;

    /**
     * 副标题
     */
    private String subtitle;

    /**
     * 作者
     */
    private String author;

    /**
     * 出版日期
     */
    private Date publicationDate;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * ISBN码
     */
    private String isbn;

    /**
     * 书籍类型，关联数据字典
     */
    private String genre;

    /**
     * 版本号
     */
    private String edition;

    /**
     * 书的简介
     */
    private String description;
}
