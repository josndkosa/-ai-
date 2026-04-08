package com.wwy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName("interview_record")
public class InterviewRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;            // 面试类型：TRADITIONAL, AI
    private String scenarioType;    // 场景类型：backend/frontend/ai等
    private String position;        // 面试岗位
    private String category;        // 面试类别
    private String difficulty;      // 难度级别
    private Integer questionCount;   // 问题数量
    private Double overallScore;     // 总体得分
    private String skillAnalysis;    // 技能分析(JSON字符串)
    private String feedback;         // 反馈建议(JSON字符串)
    private LocalDateTime createTime; // 创建时间
    private Integer duration;        // 面试时长（分钟）
    private String status;           // 状态：COMPLETED, ONGOING, TERMINATED

    // 非数据库字段，用于前端展示
    @TableField(exist = false)
    private List<QARecord> qaList;

    @TableField(exist = false)
    private Map<String, Double> skillsAnalysis;

    @TableField(exist = false)
    private List<String> suggestions;

    @TableField(exist = false)
    private String formattedCreateTime;

    public String getFormattedCreateTime() {
        if (createTime != null) {
            return createTime.toString();
        }
        return null;
    }

    // 内部类：问答记录
    @Data
    public static class QARecord {
        private String question;    // 问题
        private String answer;      // 回答
        private String feedback;    // AI反馈
        private Double score;       // 得分
    }
} 