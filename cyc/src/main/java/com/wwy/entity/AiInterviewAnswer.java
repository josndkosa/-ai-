package com.wwy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("ai_interview_answer")
public class AiInterviewAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private Long questionId;
    private String question;
    private String answerText;
    private String videoUrl;
    private String aiFeedback;
    private String aiFollowup;
    private String poseJson;
    private String expressionJson;
    private String evaluationJson;
    private Date createdAt;
    private String status; // 处理状态：已完成、处理中、处理失败
    private String errorMessage; // 错误信息
    private Date updatedAt; // 更新时间
} 