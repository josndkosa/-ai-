package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
* 角色表Entity
*/
@EqualsAndHashCode(callSuper = true)
@TableName("tb_role")
@Data
public class Role extends DataEntity<Role> {

    @Serial
    private static final long serialVersionUID = 1L;


    /**
    * 
    */
    private String roleName;

    /**
    * 角色编码
    */
    private String roleCode;

    /**
    * 是否启用
    */
    private Integer disabled;
}