package com.jiye.aitutor.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;
import java.util.Map;
@Service
public class AiService {
    private final WebClient webClient;
    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final ObjectMapper mapper = new ObjectMapper();
    public AiService(@Value("${ai.api.key}") String apiKey,
                     @Value("${ai.api.url}") String apiUrl,
                     @Value("${ai.api.model}") String model) {
        this.apiKey = apiKey; this.apiUrl = apiUrl; this.model = model;
        this.webClient = WebClient.builder().baseUrl(apiUrl).build();
    }
    public String generateQuestion(String position, String company, List<String> history) {
        return callAi(buildQuestionPrompt(position, company, history));
    }
    public String evaluateAnswer(String question, String answer) {
        return callAi(buildEvaluationPrompt(question, answer));
    }
    private String callAi(String prompt) {
        try {
            Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", prompt)),
                "temperature", 0.7,
                "max_tokens", 1024
            );
            String response = webClient.post()
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            JsonNode root = mapper.readTree(response);
            return root.get("choices").get(0).get("message").get("content").asText();
        } catch (Exception e) {
            return "AI service temporarily unavailable: " + e.getMessage();
        }
    }
    private String buildQuestionPrompt(String position, String company, List<String> history) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an interviewer. Generate a technical interview question for a ");
        sb.append(position).append(" position");
        if (company != null && !company.isBlank()) {
            sb.append(" at ").append(company);
        }
        sb.append(". The question should be specific, practical, and at a mid-to-senior level.");
        if (!history.isEmpty()) {
            sb.append(" Previous questions: ").append(String.join("; ", history));
            sb.append(". Generate a different question.");
        }
        sb.append(" Respond with ONLY the question text, no additional commentary.");
        return sb.toString();
    }
    private String buildEvaluationPrompt(String question, String answer) {
        return "You are an interviewer evaluating a candidate's answer.\n"
            + "Question: " + question + "\n"
            + "Candidate's answer: " + answer + "\n"
            + "Provide a structured evaluation with:\n"
            + "1. A score from 1-10 (where 7 is competent, 10 is exceptional)\n"
            + "2. What the candidate did well (2-3 points)\n"
            + "3. What could be improved (2-3 points)\n"
            + "4. A model answer or key points that should have been mentioned\n"
            + "Format your response as:\n"
            + "Score: X/10\n"
            + "Strengths: ...\n"
            + "Improvements: ...\n"
            + "Model Answer: ...";
    }
}
