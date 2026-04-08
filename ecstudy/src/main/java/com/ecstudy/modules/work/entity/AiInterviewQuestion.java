package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_interview_question")
public class AiInterviewQuestion {
    @TableId
    private Long id;
    @TableField("question")
    private String question;
    @TableField("type")
    private String type;
    @TableField("scenario")
    private String scenario;
    @TableField("difficulty")
    private String difficulty;
    @TableField("ability_tags")
    private String abilityTags;
    @TableField("expected_points")
    private String expectedPoints;
    @TableField("source")
    private String source;
    @TableField("status")
    private String status;
    @TableField("create_time")
    private Date createTime;
    @TableField("update_time")
    private Date updateTime;
} 