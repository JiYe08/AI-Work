package com.jiye.aitutor.controller;
import com.jiye.aitutor.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/positions")
public class PositionController {
    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getPositions() {
        List<Map<String, String>> positions = List.of(
            Map.of("name", "Java Developer", "desc", "Spring Boot, MyBatis, MySQL"),
            Map.of("name", "Frontend Developer", "desc", "Vue, React, HTML/CSS/JS"),
            Map.of("name", "Full Stack Developer", "desc", "Java + Vue/React"),
            Map.of("name", "Android Developer", "desc", "Android, Kotlin, Java"),
            Map.of("name", "Backend Developer", "desc", "Spring Cloud, Microservices"),
            Map.of("name", "Algorithm Engineer", "desc", "Data Structures, LeetCode")
        );
        return ResponseEntity.ok(ApiResponse.success(positions));
    }
}