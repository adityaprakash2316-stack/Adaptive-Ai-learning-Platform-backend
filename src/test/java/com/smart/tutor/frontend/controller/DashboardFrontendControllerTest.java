package com.smart.tutor.frontend.controller;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.educationalintelligence.factory.EducationalIntelligenceFactory;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceContext;
import com.smart.tutor.educationalintelligence.model.EducationalIntelligenceProfile;
import com.smart.tutor.educationalintelligence.policy.EducationalIntelligencePolicy;
import com.smart.tutor.educationalintelligence.service.EducationalIntelligenceService;
import com.smart.tutor.educationalintelligence.service.EducationalProfileBuilder;
import com.smart.tutor.educationalintelligence.service.EducationalSummaryBuilder;
import com.smart.tutor.educationalintelligence.validator.EducationalIntelligenceValidator;
import com.smart.tutor.frontend.assembler.StudentDashboardAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.mapper.StudentFrontendMapper;
import com.smart.tutor.frontend.viewmodel.DashboardViewModel;
import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.model.Student;
import com.smart.tutor.repository.LessonHistoryRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardFrontendControllerTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private LessonHistoryRepository lessonHistoryRepository;
    @Mock
    private AnalyticsService analyticsService;
    @Mock
    private EducationalIntelligenceService educationalIntelligenceService;
    @Mock
    private StudentFrontendMapper studentMapper;
    @Mock
    private StudentDashboardAssembler dashboardAssembler;

    private DashboardFrontendController controller;

    private final EducationalIntelligenceFactory factory = new EducationalIntelligenceFactory(
            new EducationalIntelligenceValidator(),
            new EducationalProfileBuilder(new EducationalIntelligencePolicy()),
            new EducationalSummaryBuilder());

    @BeforeEach
    void setUp() {
        controller = new DashboardFrontendController(studentRepository, lessonHistoryRepository, analyticsService,
                educationalIntelligenceService, studentMapper, dashboardAssembler);
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setId(id);
        student.setName("Ada Lovelace");
        return student;
    }

    @Test
    void dashboardReturns200WithTheAssembledViewModel() {
        Long studentId = 5L;
        Student student = student(studentId);
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));

        StudentProfileDTO profileDto = new StudentProfileDTO(studentId, "Ada Lovelace", "ada@example.com", "VISUAL",
                null, null);
        when(studentMapper.toProfileDto(student)).thenReturn(profileDto);

        StudentDashboardResponse legacy = new StudentDashboardResponse();
        when(analyticsService.buildStudentDashboard(studentId)).thenReturn(legacy);

        EducationalIntelligenceContext context = EducationalIntelligenceTestFixtures.context(studentId);
        EducationalIntelligenceProfile intelligenceProfile = factory.build(studentId, context);
        when(educationalIntelligenceService.preview(studentId)).thenReturn(intelligenceProfile);

        LessonHistory history = new LessonHistory();
        when(lessonHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId))
                .thenReturn(List.of(history, history, history));

        DashboardViewModel expectedViewModel = new DashboardViewModel(profileDto, null, null, null, null, null,
                null, null, null, null, List.of(), null);
        when(dashboardAssembler.assemble(profileDto, legacy, intelligenceProfile, 3L)).thenReturn(expectedViewModel);

        ResponseEntity<ApiResponse<DashboardViewModel>> response = controller.dashboard(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data()).isEqualTo(expectedViewModel);
    }

    @Test
    void dashboardThrows404WhenStudentDoesNotExist() {
        when(studentRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.dashboard(404L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Student not found");
    }
}
