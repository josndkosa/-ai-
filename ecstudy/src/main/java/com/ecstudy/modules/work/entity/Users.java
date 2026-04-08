package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

@Data
@TableName("users")
public class Users {
    @TableId
    private Integer userId;
    @TableField("username")
    private String username;
    @TableField("password")
    private String password;
    @TableField("role")
    private String role;
    @TableField("created_at")
    private Date createdAt;
    @TableField("status")
    private String status;
    @TableField("last_login")
    private Date lastLogin;
} 