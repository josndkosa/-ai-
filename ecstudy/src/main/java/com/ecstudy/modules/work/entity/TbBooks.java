package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
* 书籍信息表Entity
*/
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings({ "unused"})
@TableName("tb_books")
@Data
public class TbBooks extends DataEntity<TbBooks> {

private static final long serialVersionUID = 1L;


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
    * ISBN编码
    */
    private String isbn;

    /**
    * 书籍类型，字符串类型，如小说、传记、科普等，用于分类和检索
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