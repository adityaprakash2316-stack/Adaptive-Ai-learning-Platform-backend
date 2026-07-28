package com.smart.tutor.repository;

import com.smart.tutor.model.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    List<Achievement> findByStudentIdOrderByAwardedAtDesc(Long studentId);

    Optional<Achievement> findByStudentIdAndTitle(Long studentId, String title);
}
