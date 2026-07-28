package com.smart.tutor.frontend.controller;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.frontend.assembler.ProfileAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.common.PagedResponse;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.dto.student.StudentProgressDTO;
import com.smart.tutor.frontend.mapper.StudentFrontendMapper;
import com.smart.tutor.frontend.projection.StudentSummaryProjection;
import com.smart.tutor.frontend.repository.FrontendStudentRepository;
import com.smart.tutor.frontend.requests.SearchStudentsRequest;
import com.smart.tutor.frontend.responses.FrontendResponseFactory;
import com.smart.tutor.frontend.viewmodel.ProfileViewModel;
import com.smart.tutor.model.Student;
import com.smart.tutor.personalization.PersonalizationService;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.service.AnalyticsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Frontend gateway for student-facing data. Aggregates {@link StudentRepository}, {@link
 * AnalyticsService}, and {@link PersonalizationService} -- no business logic is implemented here,
 * only translation into frontend-ready DTOs and view models.
 */
@RestController
@RequestMapping("/api/frontend/student")
@Transactional(readOnly = true)
public class StudentFrontendController {

    private final StudentRepository studentRepository;
    private final FrontendStudentRepository frontendStudentRepository;
    private final AnalyticsService analyticsService;
    private final PersonalizationService personalizationService;
    private final StudentFrontendMapper studentMapper;
    private final ProfileAssembler profileAssembler;
    private final FrontendResponseFactory responseFactory;

    public StudentFrontendController(StudentRepository studentRepository,
                                      FrontendStudentRepository frontendStudentRepository,
                                      AnalyticsService analyticsService,
                                      PersonalizationService personalizationService,
                                      StudentFrontendMapper studentMapper,
                                      ProfileAssembler profileAssembler,
                                      FrontendResponseFactory responseFactory) {
        this.studentRepository = studentRepository;
        this.frontendStudentRepository = frontendStudentRepository;
        this.analyticsService = analyticsService;
        this.personalizationService = personalizationService;
        this.studentMapper = studentMapper;
        this.profileAssembler = profileAssembler;
        this.responseFactory = responseFactory;
    }

    @GetMapping("/{studentId}/profile")
    public ResponseEntity<ApiResponse<ProfileViewModel>> profile(@PathVariable Long studentId) {
        Student student = loadStudent(studentId);
        StudentProfileDTO profileDto = studentMapper.toProfileDto(student);
        ProfileViewModel viewModel = profileAssembler.assemble(profileDto, personalizationService.preview(studentId));
        return ResponseEntity.ok(responseFactory.ok(viewModel));
    }

    @GetMapping("/{studentId}/progress")
    public ResponseEntity<ApiResponse<StudentProgressDTO>> progress(@PathVariable Long studentId) {
        loadStudent(studentId);
        StudentDashboardResponse dashboard = analyticsService.buildStudentDashboard(studentId);
        StudentProgressDTO progress = new StudentProgressDTO(
                dashboard.getOverallMasteryPercent(),
                dashboard.getWeakTopics(),
                dashboard.getStrongTopics(),
                dashboard.getTotalHintUsage(),
                dashboard.getLearningStreakDays(),
                dashboard.getTotalTimeSpentMinutes());
        return ResponseEntity.ok(responseFactory.ok(progress));
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<StudentProfileDTO>> search(@Valid SearchStudentsRequest request) {
        Sort.Direction direction = "DESC".equalsIgnoreCase(request.getSortDirection())
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        PageRequest pageable = PageRequest.of(request.getPage(), request.getSize(),
                Sort.by(direction, request.getSortBy()));

        Page<StudentSummaryProjection> page = frontendStudentRepository.search(request.getQuery(),
                request.getLearningStyle(), pageable);

        List<StudentProfileDTO> content = page.getContent().stream()
                .map(projection -> new StudentProfileDTO(projection.getId(), projection.getName(),
                        projection.getEmail(), projection.getLearningStyle(), null, null))
                .toList();

        return ResponseEntity.ok(responseFactory.paged(content, page));
    }

    private Student loadStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Student not found: " + studentId));
    }
}
