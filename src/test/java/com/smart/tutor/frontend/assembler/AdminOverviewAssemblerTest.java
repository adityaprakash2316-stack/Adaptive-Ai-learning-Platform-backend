package com.smart.tutor.frontend.assembler;

import com.smart.tutor.educationalintelligence.repository.EducationalIntelligenceHistoryRepository;
import com.smart.tutor.frontend.dto.admin.SystemOverviewDTO;
import com.smart.tutor.repository.ConceptRepository;
import com.smart.tutor.repository.LessonHistoryRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.repository.TutoringSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminOverviewAssemblerTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private TutoringSessionRepository tutoringSessionRepository;
    @Mock
    private ConceptRepository conceptRepository;
    @Mock
    private LessonHistoryRepository lessonHistoryRepository;
    @Mock
    private EducationalIntelligenceHistoryRepository educationalIntelligenceHistoryRepository;

    @Test
    void assemblesTheSystemOverviewFromRepositoryCounts() {
        when(studentRepository.count()).thenReturn(42L);
        when(tutoringSessionRepository.count()).thenReturn(120L);
        when(conceptRepository.count()).thenReturn(30L);
        when(lessonHistoryRepository.count()).thenReturn(300L);
        when(educationalIntelligenceHistoryRepository.count()).thenReturn(15L);

        AdminOverviewAssembler assembler = new AdminOverviewAssembler(studentRepository, tutoringSessionRepository,
                conceptRepository, lessonHistoryRepository, educationalIntelligenceHistoryRepository);

        SystemOverviewDTO overview = assembler.assemble();

        assertThat(overview).isEqualTo(new SystemOverviewDTO(42L, 120L, 30L, 300L, 15L));
    }
}
