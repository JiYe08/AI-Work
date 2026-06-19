package com.jiye.aitutor.dto;
import java.time.LocalDateTime;
import java.util.List;
public class SessionSummaryResponse {
    private Long sessionId;
    private String position;
    private String company;
    private String status;
    private int totalQuestions;
    private int answeredQuestions;
    private double averageScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<FeedbackResponse> questions;
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    public int getAnsweredQuestions() { return answeredQuestions; }
    public void setAnsweredQuestions(int answeredQuestions) { this.answeredQuestions = answeredQuestions; }
    public double getAverageScore() { return averageScore; }
    public void setAverageScore(double averageScore) { this.averageScore = averageScore; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<FeedbackResponse> getQuestions() { return questions; }
    public void setQuestions(List<FeedbackResponse> questions) { this.questions = questions; }
}