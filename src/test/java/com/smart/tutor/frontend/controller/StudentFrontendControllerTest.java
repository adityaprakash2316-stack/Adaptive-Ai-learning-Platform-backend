package com.smart.tutor.frontend.controller;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.educationalintelligence.EducationalIntelligenceTestFixtures;
import com.smart.tutor.frontend.assembler.ProfileAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.common.PagedResponse;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.dto.student.StudentSettingsDTO;
import com.smart.tutor.frontend.mapper.StudentFrontendMapper;
import com.smart.tutor.frontend.projection.StudentSummaryProjection;
import com.smart.tutor.frontend.repository.FrontendStudentRepository;
import com.smart.tutor.frontend.requests.SearchStudentsRequest;
import com.smart.tutor.frontend.responses.FrontendResponseFactory;
import com.smart.tutor.frontend.viewmodel.ProfileViewModel;
import com.smart.tutor.model.Student;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentFrontendControllerTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private FrontendStudentRepository frontendStudentRepository;
    @Mock
    private AnalyticsService analyticsService;
    @Mock
    private PersonalizationService personalizationService;
    @Mock
    private StudentFrontendMapper studentMapper;
    @Mock
    private ProfileAssembler profileAssembler;

    private final FrontendResponseFactory responseFactory = new FrontendResponseFactory();

    private StudentFrontendController controller;

    @BeforeEach
    void setUp() {
        controller = new StudentFrontendController(studentRepository, frontendStudentRepository, analyticsService,
                personalizationService, studentMapper, profileAssembler, responseFactory);
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setId(id);
        student.setName("Ada Lovelace");
        student.setEmail("ada@example.com");
        student.setLearningStyle("VISUAL");
        return student;
    }

    @Test
    void profileReturns200WithTheAssembledProfileViewModel() {
        Long studentId = 1L;
        Student student = student(studentId);
        StudentProfileDTO profileDto = new StudentProfileDTO(studentId, "Ada Lovelace", "ada@example.com", "VISUAL",
                null, null);
        PersonalizationProfile personalizationProfile =
                EducationalIntelligenceTestFixtures.personalizationProfile(studentId, 0.6);
        ProfileViewModel viewModel = new ProfileViewModel(profileDto,
                new StudentSettingsDTO(studentId, "VISUAL", "MODERATE", 30, "MODERATE", "DETAILED", "WEEKLY",
                        "CONVERSATIONAL"));

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(studentMapper.toProfileDto(student)).thenReturn(profileDto);
        when(personalizationService.preview(studentId)).thenReturn(personalizationProfile);
        when(profileAssembler.assemble(profileDto, personalizationProfile)).thenReturn(viewModel);

        ResponseEntity<ApiResponse<ProfileViewModel>> response = controller.profile(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().data()).isEqualTo(viewModel);
    }

    @Test
    void profileThrows404WhenStudentDoesNotExist() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.profile(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void progressReturns200WithMappedProgressData() {
        Long studentId = 2L;
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student(studentId)));

        StudentDashboardResponse dashboard = new StudentDashboardResponse();
        dashboard.setOverallMasteryPercent(80.0);
        dashboard.setWeakTopics(List.of("recursion"));
        dashboard.setStrongTopics(List.of("loops"));
        dashboard.setTotalHintUsage(2);
        dashboard.setLearningStreakDays(3);
        dashboard.setTotalTimeSpentMinutes(90);
        when(analyticsService.buildStudentDashboard(studentId)).thenReturn(dashboard);

        ResponseEntity<ApiResponse<com.smart.tutor.frontend.dto.student.StudentProgressDTO>> response =
                controller.progress(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data().overallMasteryPercent()).isEqualTo(80.0);
        assertThat(response.getBody().data().learningStreakDays()).isEqualTo(3);
    }

    @Test
    void searchReturnsAPagedResponseBuiltFromTheProjectionRepository() {
        SearchStudentsRequest request = new SearchStudentsRequest();
        request.setPage(0);
        request.setSize(20);
        request.setSortBy("id");
        request.setSortDirection("ASC");

        StudentSummaryProjection projection = mock(StudentSummaryProjection.class);
        when(projection.getId()).thenReturn(3L);
        when(projection.getName()).thenReturn("Alan Turing");
        when(projection.getEmail()).thenReturn("alan@example.com");
        when(projection.getLearningStyle()).thenReturn("THEORY");

        Page<StudentSummaryProjection> page = new PageImpl<>(List.of(projection), PageRequest.of(0, 20), 1);
        when(frontendStudentRepository.search(any(), any(), any())).thenReturn(page);

        ResponseEntity<PagedResponse<StudentProfileDTO>> response = controller.search(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data()).hasSize(1);
        assertThat(response.getBody().data().get(0).name()).isEqualTo("Alan Turing");
        assertThat(response.getBody().page().totalElements()).isEqualTo(1);
    }
}
