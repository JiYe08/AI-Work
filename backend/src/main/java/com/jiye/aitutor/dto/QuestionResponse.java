package com.jiye.aitutor.dto;
public class QuestionResponse {
    private Long sessionId;
    private Long questionId;
    private String question;
    private Integer orderIndex;
    private boolean lastQuestion;
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public boolean isLastQuestion() { return lastQuestion; }
    public void setLastQuestion(boolean lastQuestion) { this.lastQuestion = lastQuestion; }
}
