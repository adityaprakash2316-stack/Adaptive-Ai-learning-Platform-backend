package com.smart.tutor.service;

import com.smart.tutor.dto.ChapterSummaryDTO;
import com.smart.tutor.dto.CreateChapterRequest;
import com.smart.tutor.dto.CreateSubjectRequest;
import com.smart.tutor.dto.GeneratedTopicDraft;
import com.smart.tutor.dto.GeneratedTopicList;
import com.smart.tutor.dto.SubjectSummaryDTO;
import com.smart.tutor.dto.TopicSummaryDTO;
import com.smart.tutor.dto.TutoringTurnResponse;
import com.smart.tutor.model.Chapter;
import com.smart.tutor.model.Concept;
import com.smart.tutor.model.Subject;
import com.smart.tutor.model.Topic;
import com.smart.tutor.repository.ChapterRepository;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.SubjectRepository;
import com.smart.tutor.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Learning Planner Mode 2: Semester -> Subject -> Chapter -> Topic. Reuses
 * the subjects/chapters/topics tables (V21) that Mode 3 (DocumentUploadService)
 * already writes into, and launches a Topic into tutoring the same lazy
 * Topic -> Concept way DocumentUploadService's javadoc describes.
 *
 * topicsForChapter is the AI-generation entry point for this mode: the
 * first time a chapter is opened with zero topics, it calls the LLM
 * (same getStructuredResponse/PromptLibrary pattern DocumentUploadService
 * uses for whole-document extraction, just scoped to one chapter with no
 * source text) and persists real Topic rows, so every later view of that
 * chapter is a plain DB read -- generation only happens once per chapter.
 */
@Service
public class SemesterLearningService {

    private static final String DEFAULT_DIFFICULTY = "MEDIUM";

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final TopicRepository topicRepository;
    private final ConceptRepository conceptRepository;
    private final TutoringService tutoringService;
    private final LlmGateway llmGateway;
    private final PromptLibrary promptLibrary;

    public SemesterLearningService(SubjectRepository subjectRepository, ChapterRepository chapterRepository,
                                    TopicRepository topicRepository, ConceptRepository conceptRepository,
                                    TutoringService tutoringService, LlmGateway llmGateway,
                                    PromptLibrary promptLibrary) {
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.topicRepository = topicRepository;
        this.conceptRepository = conceptRepository;
        this.tutoringService = tutoringService;
        this.llmGateway = llmGateway;
        this.promptLibrary = promptLibrary;
    }

    @Transactional
    public SubjectSummaryDTO createSubject(CreateSubjectRequest request) {
        Subject subject = new Subject();
        subject.setName(request.getName().trim());
        subject.setCode(request.getCode());
        subject.setSemesterNumber(request.getSemesterNumber());
        subject.setDescription(request.getDescription());
        return SubjectSummaryDTO.from(subjectRepository.save(subject));
    }

    @Transactional
    public ChapterSummaryDTO createChapter(Long subjectId, CreateChapterRequest request) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown subject: " + subjectId));
        int nextUnit = chapterRepository.findBySubjectIdOrderByUnitNumberAsc(subject.getId()).size() + 1;

        Chapter chapter = new Chapter();
        chapter.setSubjectId(subject.getId());
        chapter.setName(request.getName().trim());
        chapter.setUnitNumber(nextUnit);
        chapter.setDescription(request.getDescription());
        return ChapterSummaryDTO.from(chapterRepository.save(chapter));
    }

    public List<ChapterSummaryDTO> chaptersForSubject(Long subjectId) {
        return chapterRepository.findBySubjectIdOrderByUnitNumberAsc(subjectId).stream()
                .map(ChapterSummaryDTO::from).toList();
    }

    @Transactional
    public List<TopicSummaryDTO> topicsForChapter(Long chapterId) {
        List<Topic> existing = topicRepository.findByChapterId(chapterId);
        if (!existing.isEmpty()) {
            return existing.stream().map(TopicSummaryDTO::from).toList();
        }
        return generateTopicsForChapter(chapterId).stream().map(TopicSummaryDTO::from).toList();
    }

    /**
     * Called only when a chapter has no topics yet. Mirrors
     * DocumentUploadService's LLM-call-inside-a-request pattern, just with
     * the chapter's own name/description as the only input instead of
     * extracted document text.
     */
    private List<Topic> generateTopicsForChapter(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown chapter: " + chapterId));
        Subject subject = subjectRepository.findById(chapter.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown subject: " + chapter.getSubjectId()));

        StringBuilder userPrompt = new StringBuilder()
                .append("Subject: ").append(subject.getName())
                .append("\nChapter: ").append(chapter.getName());
        if (chapter.getDescription() != null && !chapter.getDescription().isBlank()) {
            userPrompt.append("\nChapter description: ").append(chapter.getDescription());
        }

        GeneratedTopicList generated = llmGateway.getStructuredResponse(
                promptLibrary.get("chapter_topic_generation_system"),
                userPrompt.toString(),
                GeneratedTopicList.class,
                fallbackTopics(chapter.getName()));

        List<Topic> saved = new ArrayList<>();
        if (generated.getTopics() != null) {
            for (GeneratedTopicDraft draft : generated.getTopics()) {
                if (draft.getName() == null || draft.getName().isBlank()) continue;
                Topic topic = new Topic();
                topic.setChapterId(chapter.getId());
                topic.setName(draft.getName().trim());
                topic.setDescription(draft.getDescription());
                topic.setDifficulty(normalizeDifficulty(draft.getDifficulty()));
                // Topic.Source only distinguishes MANUAL vs UPLOADED_MATERIAL; MANUAL
                // here means "reached via subject -> chapter -> topic browsing" --
                // TopicSummaryDTO.from maps that to "SEMESTER_CHAPTER" for the frontend.
                topic.setSource(Topic.Source.MANUAL);
                saved.add(topicRepository.save(topic));
            }
        }
        return saved;
    }

    private GeneratedTopicList fallbackTopics(String chapterName) {
        // Used only if the LLM call itself fails/malforms -- one topic named
        // after the chapter so opening it still produces something usable
        // rather than throwing, matching DocumentUploadService's and
        // LearnAnyTopicService's same fallback-over-failure pattern.
        GeneratedTopicDraft draft = new GeneratedTopicDraft();
        draft.setName(chapterName);
        draft.setDescription("Auto-generated placeholder topic -- reopen this chapter to retry generation.");
        draft.setDifficulty(DEFAULT_DIFFICULTY);
        return new GeneratedTopicList(List.of(draft));
    }

    private String normalizeDifficulty(String difficulty) {
        if (difficulty == null) return DEFAULT_DIFFICULTY;
        String upper = difficulty.trim().toUpperCase(Locale.ROOT);
        return switch (upper) {
            case "EASY", "MEDIUM", "HARD" -> upper;
            default -> DEFAULT_DIFFICULTY;
        };
    }

    @Transactional
    public TutoringTurnResponse launchTopic(Long topicId, Long studentId) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown topic: " + topicId));

        Chapter chapter = chapterRepository.findById(topic.getChapterId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown chapter: " + topic.getChapterId()));
        Subject subject = subjectRepository.findById(chapter.getSubjectId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown subject: " + chapter.getSubjectId()));

        Concept concept = conceptRepository.findByName(topic.getName()).orElseGet(() -> {
            Concept fresh = new Concept();
            fresh.setName(topic.getName());
            fresh.setDescription(topic.getDescription() != null ? topic.getDescription()
                    : "Auto-created from Learning Planner topic \"" + topic.getName() + "\".");
            fresh.setDifficulty(topic.getDifficulty() != null ? topic.getDifficulty() : DEFAULT_DIFFICULTY);
            fresh.setSubject(subject.getName());
            return conceptRepository.save(fresh);
        });

        return tutoringService.startSession(studentId, concept.getId());
    }
}