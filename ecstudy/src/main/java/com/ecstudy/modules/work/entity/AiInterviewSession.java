package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ecstudy.common.entity.DataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("ai_interview_session")
@SuppressWarnings({ "unused"})
public class AiInterviewSession extends DataEntity<AiInterviewSession> {
    private String userId;
    private String position;
    private String scenario;
    private java.util.Date startTime;
    private java.util.Date endTime;
    private String status;
    private String aiAbilityScores;
    private String aiFeedback;
} 