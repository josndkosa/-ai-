package com.wwy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_interview_question")
public class AiInterviewQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String question;
    private String type;
    private String scenario;
    private String difficulty;
    private String abilityTags;
    private String expectedPoints;
    private String source;
    private String status;
    private Date createTime;
    private Date updateTime;
} 