package com.smart.tutor.controller;

import com.smart.tutor.dto.ChapterSummaryDTO;
import com.smart.tutor.dto.CreateChapterRequest;
import com.smart.tutor.dto.CreateSubjectRequest;
import com.smart.tutor.dto.SubjectSummaryDTO;
import com.smart.tutor.dto.TopicSummaryDTO;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.service.SemesterLearningService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Learning Planner Mode 2: Semester -> Subject -> Chapter -> Topic.
 * Launching a topic returns a TutoringTurnResponse and hands off to the
 * same TutoringController chat chain the AI Tutor page already uses -- see
 * SemesterLearningService's javadoc.
 */
@RestController
@RequestMapping("/api/learning-planner/semester")
@CrossOrigin(origins = "*")
public class SemesterLearningController {

    private final SemesterLearningService semesterLearningService;

    public SemesterLearningController(SemesterLearningService semesterLearningService) {
        this.semesterLearningService = semesterLearningService;
    }

    @PostMapping("/subjects")
    public SubjectSummaryDTO createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        return semesterLearningService.createSubject(request);
    }

    @PostMapping("/subjects/{subjectId}/chapters")
    public ChapterSummaryDTO createChapter(@PathVariable Long subjectId, @Valid @RequestBody CreateChapterRequest request) {
        return semesterLearningService.createChapter(subjectId, request);
    }

    @GetMapping("/subjects/{subjectId}/chapters")
    public List<ChapterSummaryDTO> chaptersForSubject(@PathVariable Long subjectId) {
        return semesterLearningService.chaptersForSubject(subjectId);
    }

    @GetMapping("/chapters/{chapterId}/topics")
    public List<TopicSummaryDTO> topicsForChapter(@PathVariable Long chapterId) {
        return semesterLearningService.topicsForChapter(chapterId);
    }

    @PostMapping("/topics/{topicId}/launch")
    public TutoringTurnResponse launchTopic(@PathVariable Long topicId, @RequestParam Long studentId) {
        return semesterLearningService.launchTopic(topicId, studentId);
    }
}