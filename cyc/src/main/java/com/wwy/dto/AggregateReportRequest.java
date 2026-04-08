package com.wwy.dto;

import java.util.List;
import java.util.Map;

public class AggregateReportRequest {
    private List<ResultItem> results;
    private Long sessionId;

    public List<ResultItem> getResults() {
        return results;
    }
    public void setResults(List<ResultItem> results) {
        this.results = results;
    }

    public Long getSessionId() {
        return sessionId;
    }
    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public static class ResultItem {
        private String question;
        private Map<String, Object> pose;
        private Map<String, Object> expression;
        private Map<String, Object> evaluation;
        private String asrText;
        private String comment;

        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public Map<String, Object> getPose() { return pose; }
        public void setPose(Map<String, Object> pose) { this.pose = pose; }
        public Map<String, Object> getExpression() { return expression; }
        public void setExpression(Map<String, Object> expression) { this.expression = expression; }
        public Map<String, Object> getEvaluation() { return evaluation; }
        public void setEvaluation(Map<String, Object> evaluation) { this.evaluation = evaluation; }
        public String getAsrText() { return asrText; }
        public void setAsrText(String asrText) { this.asrText = asrText; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
} 