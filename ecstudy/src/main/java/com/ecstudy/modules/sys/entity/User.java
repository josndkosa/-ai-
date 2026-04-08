package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
* 系统用户表Entity
*/
@EqualsAndHashCode(callSuper = true)
@SuppressWarnings({ "unused"})
@TableName("tb_user")
@Data
public class User extends DataEntity<User> {

private static final long serialVersionUID = 1L;

    /**
    * 登录名
    */
    private String loginName;

    /**
    * 密码
    */
    private String password;

    /**
     * 密码盐
     */
    private String salt;

    /**
    * 真实姓名
    */
    private String name;

    /**
    * 手机号码
    */
    private String mobile;

    /**
    * 全局身份ID
    */
    private String openId;

    /**
    * 是否启用
    */
    private Integer disabled;

}