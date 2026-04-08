package com.ecstudy.modules.work.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_interview_answer")
public class AiInterviewSessionQa {
    @TableId
    private Long id;
    @TableField("session_id")
    private Long sessionId;
    @TableField("question_id")
    private Long questionId;
    @TableField("answer_text")
    private String answerText;
    @TableField("video_url")
    private String videoUrl;
    @TableField("ai_feedback")
    private String aiFeedback;
    @TableField("ai_followup")
    private String aiFollowup;
    @TableField("pose_json")
    private String poseJson;
    @TableField("expression_json")
    private String expressionJson;
    @TableField("evaluation_json")
    private String evaluationJson;
    @TableField("created_at")
    private Date createdAt;
    @TableField("question")
    private String question;
} 