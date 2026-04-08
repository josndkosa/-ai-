package com.wwy.entity;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class InterviewStatistics {
    private Integer totalInterviews;     // 总面试次数
    private Double averageScore;         // 平均得分
    private String recentProgress;       // 最近进展

    // 面试类型分布
    private Map<String, Integer> typeDistribution;

    // 场景类型分布
    private Map<String, Integer> scenarioDistribution;

    // 岗位分布
    private Map<String, Integer> positionDistribution;

    // 难度分布
    private Map<String, Integer> difficultyDistribution;

    // 技能分析（平均分）
    private Map<String, Double> skillsAnalysis;

    // 进度趋势
    private List<ProgressTrend> progressTrend;

    @Data
    public static class ProgressTrend {
        private String month;    // 月份
        private Double score;    // 得分
    }
} 