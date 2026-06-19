package com.jiye.aitutor.controller;
import com.jiye.aitutor.dto.*;
import com.jiye.aitutor.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/interviews")
public class InterviewController {
    private final InterviewService interviewService;
    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<QuestionResponse>> start(
            Authentication auth, @Valid @RequestBody StartInterviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
            interviewService.startInterview((Long)auth.getPrincipal(), request)));
    }
    @PostMapping("/{sessionId}/questions/{questionId}/answer")
    public ResponseEntity<ApiResponse<FeedbackResponse>> answer(
            Authentication auth, @PathVariable Long sessionId,
            @PathVariable Long questionId, @Valid @RequestBody AnswerRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
            interviewService.answerQuestion(
                (Long)auth.getPrincipal(), sessionId, questionId, request)));
    }
    @PostMapping("/{sessionId}/next")
    public ResponseEntity<ApiResponse<QuestionResponse>> next(
            Authentication auth, @PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success(
            interviewService.nextQuestion((Long)auth.getPrincipal(), sessionId)));
    }
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<SessionListItem>>> history(
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
            interviewService.getHistory((Long)auth.getPrincipal())));
    }
    @GetMapping("/{sessionId}/report")
    public ResponseEntity<ApiResponse<SessionSummaryResponse>> report(
            Authentication auth, @PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success(
            interviewService.getSessionReport((Long)auth.getPrincipal(), sessionId)));
    }
}