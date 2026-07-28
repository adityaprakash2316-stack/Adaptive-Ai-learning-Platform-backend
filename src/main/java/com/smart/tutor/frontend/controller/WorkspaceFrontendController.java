package com.smart.tutor.frontend.controller;

import com.smart.tutor.frontend.assembler.WorkspaceAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.mapper.StudentFrontendMapper;
import com.smart.tutor.frontend.viewmodel.WorkspaceViewModel;
import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.model.Student;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.repository.LessonHistoryRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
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
 * Frontend gateway for {@code GET /api/frontend/workspace/{studentId}}. Only reads lesson and
 * tutor session history (never {@code render}/{@code next}, which are session-mutating), so
 * loading a workspace view never itself creates new history rows.
 */
@RestController
@RequestMapping("/api/frontend/workspace")
@Transactional(readOnly = true)
public class WorkspaceFrontendController {

    private final StudentRepository studentRepository;
    private final LessonHistoryRepository lessonHistoryRepository;
    private final TutorHistoryRepository tutorHistoryRepository;
    private final StudentFrontendMapper studentMapper;
    private final WorkspaceAssembler workspaceAssembler;

    public WorkspaceFrontendController(StudentRepository studentRepository,
                                        LessonHistoryRepository lessonHistoryRepository,
                                        TutorHistoryRepository tutorHistoryRepository,
                                        StudentFrontendMapper studentMapper,
                                        WorkspaceAssembler workspaceAssembler) {
        this.studentRepository = studentRepository;
        this.lessonHistoryRepository = lessonHistoryRepository;
        this.tutorHistoryRepository = tutorHistoryRepository;
        this.studentMapper = studentMapper;
        this.workspaceAssembler = workspaceAssembler;
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<WorkspaceViewModel>> workspace(@PathVariable Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Student not found: " + studentId));

        StudentProfileDTO profile = studentMapper.toProfileDto(student);
        List<LessonHistory> lessonHistory = lessonHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        List<TutorHistory> tutorHistory = tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId);

        WorkspaceViewModel viewModel = workspaceAssembler.assemble(profile, lessonHistory, tutorHistory);
        return ResponseEntity.ok(ApiResponse.ok(viewModel));
    }
}
