package com.ecstudy.modules.work.result;

import lombok.Data;

/**
* 书籍信息表Entity
*/
@SuppressWarnings({ "unused"})
@Data
public class BooksListResult {

    private Long id;


    /**
    * 书名
    */
    private String bookName;

    /**
    * 副标题
    */
    private String subtitle;

    /**
    * 作者
    */
    private String author;

    /**
    * 出版社
    */
    private String publisher;

    /**
    * ISBN编码
    */
    private String isbn;

    /**
    * 书籍类型，字符串类型，如小说、传记、科普等，用于分类和检索
    */
    private String bookGenre;

    /**
    * 版本号
    */
    private String edition;

    /**
    * 书的简介
    */
    private String description;
}