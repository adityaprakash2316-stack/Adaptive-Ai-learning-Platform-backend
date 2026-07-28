package com.smart.tutor.repository;

import com.smart.tutor.model.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByConceptId(Long conceptId);
    List<QuizQuestion> findByConceptIdAndType(Long conceptId, QuizQuestion.Type type);
    List<QuizQuestion> findByStudentIdAndConceptId(Long studentId, Long conceptId);
}
