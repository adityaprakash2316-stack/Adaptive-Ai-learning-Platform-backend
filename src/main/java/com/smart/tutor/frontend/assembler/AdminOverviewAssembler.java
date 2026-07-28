package com.smart.tutor.frontend.assembler;

import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import com.smart.tutor.frontend.dto.admin.SystemOverviewDTO;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.LessonHistoryRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.repository.TutoringSessionRepository;
import org.springframework.stereotype.Component;

@Component
public class AdminOverviewAssembler {

    private final StudentRepository studentRepository;
    private final TutoringSessionRepository tutoringSessionRepository;
    private final ConceptRepository conceptRepository;
    private final LessonHistoryRepository lessonHistoryRepository;
    private final EducationalIntelligenceHistoryRepository educationalIntelligenceHistoryRepository;

    public AdminOverviewAssembler(StudentRepository studentRepository,
                                   TutoringSessionRepository tutoringSessionRepository,
                                   ConceptRepository conceptRepository,
                                   LessonHistoryRepository lessonHistoryRepository,
                                   EducationalIntelligenceHistoryRepository educationalIntelligenceHistoryRepository) {
        this.studentRepository = studentRepository;
        this.tutoringSessionRepository = tutoringSessionRepository;
        this.conceptRepository = conceptRepository;
        this.lessonHistoryRepository = lessonHistoryRepository;
        this.educationalIntelligenceHistoryRepository = educationalIntelligenceHistoryRepository;
    }

    public SystemOverviewDTO assemble() {
        return new SystemOverviewDTO(
                studentRepository.count(),
                tutoringSessionRepository.count(),
                conceptRepository.count(),
                lessonHistoryRepository.count(),
                educationalIntelligenceHistoryRepository.count());
    }
}
