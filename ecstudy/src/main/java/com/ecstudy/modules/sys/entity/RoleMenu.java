package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
* 角色菜单表Entity
*/
@SuppressWarnings({ "unused"})
@EqualsAndHashCode(callSuper = true)
@TableName("tb_role_menu")
@Data
public class RoleMenu extends DataEntity<RoleMenu> {

    @Serial
    private static final long serialVersionUID = 1L;


    /**
    * 角色编号
    */
    private Long roleId;

    /**
    * 菜单编号
    */
    private Long menuId;
}