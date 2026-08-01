package com.smart.tutor.repository;

import com.smart.tutor.model.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findBySubjectIdOrderByUnitNumberAsc(Long subjectId);
}