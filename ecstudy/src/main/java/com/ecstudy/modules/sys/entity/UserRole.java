package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 用户角色表Entity
*/
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings({ "unused"})
@TableName("tb_user_role")
@Data
public class UserRole extends DataEntity<UserRole> {

private static final long serialVersionUID = 1L;


    /**
    * 
    */
    private Long roleId;

    /**
    * 
    */
    private Long userId;

}