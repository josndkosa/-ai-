package com.wwy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_interview_session")
public class AiInterviewSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String position;
    private String scenario;
    private Date startTime;
    private Date endTime;
    private String status;
    @TableField("ai_ability_scores")
    private String aiAbilityScores; // 能力分析分数（JSON）
    @TableField("ai_feedback")
    private String aiFeedback; // AI综合评价
} 