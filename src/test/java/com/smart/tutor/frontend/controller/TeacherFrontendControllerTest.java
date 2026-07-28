package com.smart.tutor.frontend.controller;

import com.smart.tutor.dto.TeacherDashboardResponse;
import com.smart.tutor.frontend.assembler.TeacherOverviewAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.teacher.AtRiskStudentDTO;
import com.smart.tutor.frontend.dto.teacher.TeacherOverviewDTO;
import com.smart.tutor.frontend.responses.FrontendResponseFactory;
import com.smart.tutor.model.Student;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.service.AnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeacherFrontendControllerTest {

    @Mock
    private AnalyticsService analyticsService;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private TeacherOverviewAssembler teacherOverviewAssembler;

    private final FrontendResponseFactory responseFactory = new FrontendResponseFactory();

    private TeacherFrontendController controller;

    @BeforeEach
    void setUp() {
        controller = new TeacherFrontendController(analyticsService, studentRepository, teacherOverviewAssembler,
                responseFactory);
    }

    @Test
    void overviewReturns200WithTheAssembledOverview() {
        TeacherDashboardResponse dashboard = new TeacherDashboardResponse();
        TeacherOverviewDTO overviewDto = new TeacherOverviewDTO(List.of(), List.of(), 0, 50.0, 2.0, "narrative");
        when(analyticsService.buildTeacherDashboard()).thenReturn(dashboard);
        when(teacherOverviewAssembler.assembleOverview(dashboard)).thenReturn(overviewDto);

        ResponseEntity<ApiResponse<TeacherOverviewDTO>> response = controller.overview();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data()).isEqualTo(overviewDto);
    }

    @Test
    void atRiskStudentsResolvesIdsToStudentsAndDelegatesAssembly() {
        TeacherDashboardResponse dashboard = new TeacherDashboardResponse();
        dashboard.setAtRiskStudentIds(List.of(1L, 2L));
        when(analyticsService.buildTeacherDashboard()).thenReturn(dashboard);

        Student student1 = new Student();
        student1.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student1));
        when(studentRepository.findById(2L)).thenReturn(Optional.empty());

        List<AtRiskStudentDTO> expected = List.of(new AtRiskStudentDTO(1L, "Ada Lovelace", "ada@example.com"));
        when(teacherOverviewAssembler.assembleAtRiskStudents(any(), any())).thenReturn(expected);

        ResponseEntity<ApiResponse<List<AtRiskStudentDTO>>> response = controller.atRiskStudents();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data()).isEqualTo(expected);
    }

    @Test
    void atRiskStudentsHandlesANullIdListGracefully() {
        TeacherDashboardResponse dashboard = new TeacherDashboardResponse();
        when(analyticsService.buildTeacherDashboard()).thenReturn(dashboard);
        when(teacherOverviewAssembler.assembleAtRiskStudents(any(), any())).thenReturn(List.of());

        ResponseEntity<ApiResponse<List<AtRiskStudentDTO>>> response = controller.atRiskStudents();

        assertThat(response.getBody().data()).isEmpty();
    }
}
