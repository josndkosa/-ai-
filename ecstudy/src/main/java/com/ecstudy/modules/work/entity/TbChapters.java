package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 章节信息Entity
*/
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings({ "unused"})
@TableName("tb_chapters")
@Data
public class TbChapters extends DataEntity<TbChapters> {

private static final long serialVersionUID = 1L;


    /**
    * 书籍id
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
    * 内容正文
    */
    private String body;
}