package com.wwy.dto;

public class InterviewFeedbackRequest {
    private String question;
    private String answer;
    private boolean appendMode;
    private Long questionId;

    public String getQuestion() {
        return question;
    }
    public void setQuestion(String question) {
        this.question = question;
    }
    public String getAnswer() {
        return answer;
    }
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    public boolean isAppendMode() {
        return appendMode;
    }
    public void setAppendMode(boolean appendMode) {
        this.appendMode = appendMode;
    }
    public Long getQuestionId() {
        return questionId;
    }
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
} 