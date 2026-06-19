package com.jiye.aitutor.service;
import com.jiye.aitutor.dto.*;
import com.jiye.aitutor.entity.InterviewQuestion;
import com.jiye.aitutor.entity.InterviewSession;
import com.jiye.aitutor.entity.User;
import com.jiye.aitutor.repository.InterviewQuestionRepository;
import com.jiye.aitutor.repository.InterviewSessionRepository;
import com.jiye.aitutor.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
@Service
public class InterviewService {
    private final InterviewSessionRepository sessionRepo;
    private final InterviewQuestionRepository questionRepo;
    private final UserRepository userRepo;
    private final AiService aiService;
    public InterviewService(InterviewSessionRepository sessionRepo,
                            InterviewQuestionRepository questionRepo,
                            UserRepository userRepo, AiService aiService) {
        this.sessionRepo = sessionRepo;
        this.questionRepo = questionRepo;
        this.userRepo = userRepo;
        this.aiService = aiService;
    }
    @Transactional
    public QuestionResponse startInterview(Long userId, StartInterviewRequest req) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setPosition(req.getPosition());
        session.setCompany(req.getCompany());
        session = sessionRepo.save(session);
        String questionText = aiService.generateQuestion(
            req.getPosition(), req.getCompany(), List.of());
        InterviewQuestion q = new InterviewQuestion();
        q.setSession(session); q.setQuestion(questionText); q.setOrderIndex(1);
        q = questionRepo.save(q);
        QuestionResponse resp = new QuestionResponse();
        resp.setSessionId(session.getId());
        resp.setQuestionId(q.getId());
        resp.setQuestion(q.getQuestion());
        resp.setOrderIndex(1);
        resp.setLastQuestion(false);
        return resp;
    }
    @Transactional
    public FeedbackResponse answerQuestion(Long userId, Long sessionId,
            Long questionId, AnswerRequest req) {
        InterviewQuestion q = questionRepo.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found"));
        InterviewSession session = q.getSession();
        if (!session.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        q.setUserAnswer(req.getAnswer());
        String feedback = aiService.evaluateAnswer(q.getQuestion(), req.getAnswer());
        q.setAiFeedback(feedback);
        int score = extractScore(feedback);
        q.setScore(score);
        questionRepo.save(q);
        FeedbackResponse resp = new FeedbackResponse();
        resp.setQuestionId(q.getId());
        resp.setScore(score);
        resp.setFeedback(feedback);
        return resp;
    }
    @Transactional
    public QuestionResponse nextQuestion(Long userId, Long sessionId) {
        InterviewSession session = sessionRepo.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getUser().getId().equals(userId))
            throw new RuntimeException("Access denied");
        int count = questionRepo.countBySessionId(sessionId);
        if (count >= 5) {
            session.setStatus("COMPLETED");
            sessionRepo.save(session);
            QuestionResponse resp = new QuestionResponse();
            resp.setLastQuestion(true);
            return resp;
        }
        List<String> history = questionRepo
            .findBySessionIdOrderByOrderIndexAsc(sessionId)
            .stream().map(InterviewQuestion::getQuestion).toList();
        String questionText = aiService.generateQuestion(
            session.getPosition(), session.getCompany(), history);
        InterviewQuestion q = new InterviewQuestion();
        q.setSession(session); q.setQuestion(questionText); q.setOrderIndex(count + 1);
        q = questionRepo.save(q);
        QuestionResponse resp = new QuestionResponse();
        resp.setSessionId(session.getId());
        resp.setQuestionId(q.getId());
        resp.setQuestion(q.getQuestion());
        resp.setOrderIndex(count + 1);
        resp.setLastQuestion(false);
        return resp;
    }
    public List<SessionListItem> getHistory(Long userId) {
        return sessionRepo.findByUserIdOrderByCreatedAtDesc(userId)
            .stream().map(s -> {
                SessionListItem item = new SessionListItem();
                item.setId(s.getId());
                item.setPosition(s.getPosition());
                item.setStatus(s.getStatus());
                item.setQuestionCount(s.getQuestionCount() != null
                    ? s.getQuestionCount() : 0);
                item.setCreatedAt(s.getCreatedAt());
                return item;
            }).toList();
    }
    public SessionSummaryResponse getSessionReport(Long userId, Long sessionId) {
        InterviewSession session = sessionRepo.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));
        if (!session.getUser().getId().equals(userId))
            throw new RuntimeException("Access denied");
        List<InterviewQuestion> questions = questionRepo
            .findBySessionIdOrderByOrderIndexAsc(sessionId);
        SessionSummaryResponse resp = new SessionSummaryResponse();
        resp.setSessionId(session.getId());
        resp.setPosition(session.getPosition());
        resp.setCompany(session.getCompany());
        resp.setStatus(session.getStatus());
        resp.setTotalQuestions(questions.size());
        resp.setAnsweredQuestions((int) questions.stream()
            .filter(q -> q.getUserAnswer() != null).count());
        resp.setAverageScore(questions.stream()
            .filter(q -> q.getScore() != null)
            .mapToInt(InterviewQuestion::getScore)
            .average().orElse(0.0));
        resp.setCreatedAt(session.getCreatedAt());
        List<FeedbackResponse> feedbacks = new ArrayList<>();
        for (InterviewQuestion q : questions) {
            FeedbackResponse fb = new FeedbackResponse();
            fb.setQuestionId(q.getId());
            fb.setFeedback(q.getAiFeedback());
            fb.setScore(q.getScore() != null ? q.getScore() : 0);
            feedbacks.add(fb);
        }
        resp.setQuestions(feedbacks);
        return resp;
    }
    private int extractScore(String feedback) {
        try {
            String[] lines = feedback.split("\\n");
            for (String line : lines) {
                String t = line.trim().toLowerCase();
                if (t.startsWith("score:")) {
                    String num = line.replaceAll("[^0-9/]", "");
                    if (num.contains("/")) {
                        return Integer.parseInt(num.split("/")[0]);
                    }
                }
            }
        } catch (Exception e) {}
        return 5;
    }
}