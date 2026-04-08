package com.ecstudy.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Date;

/**
 * 外部用户映射表Entity
 */
@EqualsAndHashCode(callSuper = true)
@TableName("sys_external_user")
@Data
public class ExternalUser extends BaseEntity<ExternalUser> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 外部用户ID
     */
    private Integer externalUserId;

    /**
     * 外部用户名
     */
    private String externalUsername;

    /**
     * 系统代码
     */
    private String systemCode;

    /**
     * 内部用户ID
     */
    private Long userId;

    /**
     * 是否启用
     */
    private Integer enabled;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 备注
     */
    private String remarks;
    
    /**
     * 排除父类中与数据库不匹配的字段
     */
    @TableField(exist = false)
    private Date createDate;
    
    @TableField(exist = false)
    private Date updateDate;
    
    @TableField(exist = false)
    private Integer delFlag;
} 