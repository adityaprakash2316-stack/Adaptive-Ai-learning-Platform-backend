package com.smart.tutor.controller;

import com.smart.tutor.dto.QuizGenerationRequest;
import com.smart.tutor.model.QuizQuestion;
import com.smart.tutor.repository.QuizQuestionRepository;
import com.smart.tutor.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@CrossOrigin(origins = "*")
public class QuizController {

    private final QuizService quizService;
    private final QuizQuestionRepository quizQuestionRepository;

    public QuizController(QuizService quizService, QuizQuestionRepository quizQuestionRepository) {
        this.quizService = quizService;
        this.quizQuestionRepository = quizQuestionRepository;
    }

    @PostMapping("/generate")
    public List<QuizQuestion> generate(@Valid @RequestBody QuizGenerationRequest request) {
        int count = request.getCount() != null ? request.getCount() : 5;
        return quizService.generateQuiz(request.getStudentId(), request.getConceptId(), count, request.getType());
    }

    @GetMapping("/concept/{conceptId}")
    public List<QuizQuestion> listByConcept(@PathVariable Long conceptId) {
        return quizQuestionRepository.findByConceptId(conceptId);
    }

    @GetMapping("/student/{studentId}/concept/{conceptId}")
    public List<QuizQuestion> listForStudent(@PathVariable Long studentId, @PathVariable Long conceptId) {
        return quizQuestionRepository.findByStudentIdAndConceptId(studentId, conceptId);
    }
}
