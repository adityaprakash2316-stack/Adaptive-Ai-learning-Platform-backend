package com.smart.tutor.repository;

import com.smart.tutor.model.TutoringSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TutoringSessionRepository extends JpaRepository<TutoringSession, Long> {
    List<TutoringSession> findByStudentId(Long studentId);
    List<TutoringSession> findByStudentIdAndStatus(Long studentId, TutoringSession.Status status);
    List<TutoringSession> findByStatus(TutoringSession.Status status);
}
