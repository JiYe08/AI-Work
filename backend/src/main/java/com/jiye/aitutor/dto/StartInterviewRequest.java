package com.jiye.aitutor.dto;
import jakarta.validation.constraints.NotBlank;
public class StartInterviewRequest {
    @NotBlank private String position;
    private String company;
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
}