package com.wwy.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName("interview_statistics")
public class InterviewStatistics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer totalInterviews;      // 总面试次数
    private Double averageScore;          // 平均分数
    private Map<String, Integer> typeDistribution;        // 面试类型分布
    private Map<String, Integer> scenarioDistribution;    // 场景类型分布
    private Map<String, Integer> positionDistribution;    // 岗位分布
    private Map<String, Integer> difficultyDistribution;  // 难度分布
    private Map<String, Double> skillScores;             // 各项技能得分
    private List<InterviewTrend> recentTrends;          // 最近趋势
    private Map<String, Double> improvementAreas;        // 需要提升的领域
    private Map<String, Double> skillsAnalysis;
    private List<ProgressTrend> progressTrend;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    @Data
    public static class InterviewTrend {
        private String date;
        private Double score;
        private String type;
        private String position;
    }

    @Data
    public static class ProgressTrend {
        private String month;
        private Double score;
    }
} 