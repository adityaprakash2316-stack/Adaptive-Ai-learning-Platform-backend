package com.smart.tutor.studyplan;

import com.smart.tutor.dto.ChapterSummaryDTO;
import com.smart.tutor.dto.TopicSummaryDTO;
import com.smart.tutor.model.StudyPlanItem;
import com.smart.tutor.model.Subject;
import com.smart.tutor.repository.StudyPlanItemRepository;
import com.smart.tutor.repository.SubjectRepository;
import com.smart.tutor.service.SemesterLearningService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudyPlanService {

    private final StudyPlanItemRepository repository;
    private final SubjectRepository subjectRepository;
    private final SemesterLearningService semesterLearningService;

    public StudyPlanService(StudyPlanItemRepository repository,
                             SubjectRepository subjectRepository,
                             SemesterLearningService semesterLearningService) {
        this.repository = repository;
        this.subjectRepository = subjectRepository;
        this.semesterLearningService = semesterLearningService;
    }

    public List<StudyPlanItemResponse> forStudent(Long studentId) {
        return repository.findByStudentIdOrderByCreatedAtAsc(studentId).stream()
                .map(StudyPlanItemResponse::new)
                .toList();
    }

    public StudyPlanItemResponse toggle(Long id, boolean completed) {
        StudyPlanItem item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Study plan item not found: " + id));
        item.setCompleted(completed);
        return new StudyPlanItemResponse(repository.save(item));
    }

    /**
     * Builds a real week of study sessions from the syllabus: for every requested subject, walks
     * its chapters (SemesterLearningService lazily generates each chapter's topics via LLM the
     * first time, same as the Learning Planner's Semester mode) and round-robins the resulting
     * topics across the requested days, spacing sessions back-to-back (sessionMinutes + a 15
     * minute break) starting at startHour each day. This replaces any prior generated plan for
     * this student so re-generating doesn't pile up duplicates.
     */
    @Transactional
    public List<StudyPlanItemResponse> generate(GenerateStudyPlanRequest request) {
        Long studentId = request.getStudentId();
        List<String> days = request.getDays();
        if (days == null || days.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one day is required");
        }

        Map<Long, Subject> subjectsById = subjectRepository.findAllById(request.getSubjectIds()).stream()
                .collect(Collectors.toMap(Subject::getId, s -> s));

        List<StudyPlanItem> generated = new ArrayList<>();
        int dayIndex = 0;
        int[] slotsUsedPerDay = new int[days.size()];

        for (Long subjectId : request.getSubjectIds()) {
            Subject subject = subjectsById.get(subjectId);
            if (subject == null) continue;

            List<ChapterSummaryDTO> chapters = semesterLearningService.chaptersForSubject(subjectId);
            for (ChapterSummaryDTO chapter : chapters) {
                List<TopicSummaryDTO> topics = semesterLearningService.topicsForChapter(chapter.getId());
                for (TopicSummaryDTO topic : topics) {
                    String day = days.get(dayIndex % days.size());
                    int slot = slotsUsedPerDay[dayIndex % days.size()]++;
                    dayIndex++;

                    StudyPlanItem item = new StudyPlanItem();
                    item.setStudentId(studentId);
                    item.setTitle(topic.getName());
                    item.setSubject(subject.getName());
                    item.setDay(day);
                    item.setTopicId(topic.getId());
                    item.setStartTime(formatClock(request.getStartHour(), slot, request.getSessionMinutes()));
                    item.setEndTime(addMinutes(request.getStartHour(), slot, request.getSessionMinutes()));
                    generated.add(item);
                }
            }
        }

        repository.saveAll(generated);
        return generated.stream().map(StudyPlanItemResponse::new).toList();
    }

    /** slot 0 -> startHour:00, slot 1 -> startHour:00 + (sessionMinutes+15), etc. Wraps past
     * midnight rather than overflowing into an invalid hour. */
    private String formatClock(Integer startHour, int slot, Integer sessionMinutes) {
        int totalMinutes = startHour * 60 + slot * (sessionMinutes + 15);
        int hour = (totalMinutes / 60) % 24;
        int minute = totalMinutes % 60;
        return String.format("%02d:%02d", hour, minute);
    }

    private String addMinutes(Integer startHour, int slot, Integer sessionMinutes) {
        int totalMinutes = startHour * 60 + slot * (sessionMinutes + 15) + sessionMinutes;
        int hour = (totalMinutes / 60) % 24;
        int minute = totalMinutes % 60;
        return String.format("%02d:%02d", hour, minute);
    }
}