package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 字典管理表Entity
*/
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings({ "unused"})
@TableName("tb_dict")
@Data
public class Dict extends DataEntity<Dict> {

private static final long serialVersionUID = 1L;


    /**
    * 数据值
    */
    private String value;

    /**
    * 标签名
    */
    private String label;

    /**
    * 类型
    */
    private String type;

    /**
    * 描述
    */
    private String description;

    /**
    * 排序（升序）
    */
    private Integer sort;

    /**
    * 父级编号
    */
    private String parentId;
}