package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
@TableName("user_info")
public class UserInfo {
    @TableId
    private Integer userId;
    @TableField("phone_number")
    private String phoneNumber;
    @TableField("avatar_url")
    private String avatarUrl;
    @TableField("email")
    private String email;
    @TableField("name")
    private String name;
    @TableField("age")
    private Integer age;
    @TableField("education_level")
    private String educationLevel;
    @TableField("address")
    private String address;
    @TableField("interests")
    private String interests;
    @TableField("profession")
    private String profession;
    @TableField("job_years")
    private Integer jobYears;
    @TableField("skills")
    private String skills;
    @TableField("target_position")
    private String targetPosition;
    @TableField("interview_count")
    private Integer interviewCount;
    @TableField("last_interview_date")
    private java.util.Date lastInterviewDate;
} 