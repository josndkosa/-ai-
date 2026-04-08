package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
* 菜单表Entity
*/
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings({ "unused"})
@TableName("tb_menu")
@Data
public class Menu extends DataEntity<Menu> {

    @Serial
    private static final long serialVersionUID = 1L;


    /**
    * 父级编号
    */
    private Long parentId;

    /**
    * 所有父级编号
    */
    private String parentIds;

    /**
    * 名称
    */
    private String name;

    /**
    * 排序
    */
    private Integer sort;

    /**
    * 链接
    */
    private String href;

    /**
    * 目标
    */
    private String target;

    /**
    * 图标
    */
    private String icon;

    /**
    * 是否在菜单中显示
    */
    private String isShow;

    /**
    * 权限标识
    */
    private String permission;

}