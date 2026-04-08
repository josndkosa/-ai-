package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_interview_answer")
public class AiInterviewAnswer {
    private Long id;
    private Long sessionId;
    private Long questionId;
    private String answerText;
    private String videoUrl;
    private String aiFeedback;
    private String aiFollowup;
    private String poseJson;
    private String expressionJson;
    private String evaluationJson;
    private Date createdAt;
    private String question;
} 