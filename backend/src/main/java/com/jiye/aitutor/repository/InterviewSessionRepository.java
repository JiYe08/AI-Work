package com.jiye.aitutor.repository;
import com.jiye.aitutor.entity.InterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {
    List<InterviewSession> findByUserIdOrderByCreatedAtDesc(Long userId);
}