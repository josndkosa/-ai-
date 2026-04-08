package com.wwy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.List;

@Data
@TableName("interview_question")
public class InterviewQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;            // technical, behavioral, comprehensive等
    @TableField("scenario_type")
    private String scenarioType;    // backend, frontend, ai等
    private String question;        // 问题内容
    private String difficulty;      // 难度级别
    private String category;        // 问题类别
    @TableField("expected_points")
    private List<String> expectedPoints;  // 期望的答题要点
} 