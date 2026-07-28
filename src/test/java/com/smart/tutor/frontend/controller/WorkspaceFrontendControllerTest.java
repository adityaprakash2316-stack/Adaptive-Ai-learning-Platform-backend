package com.smart.tutor.frontend.controller;

import com.smart.tutor.frontend.assembler.WorkspaceAssembler;
import com.smart.tutor.frontend.common.ApiResponse;
import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.mapper.StudentFrontendMapper;
import com.smart.tutor.frontend.viewmodel.QuickActionsViewModel;
import com.smart.tutor.frontend.viewmodel.RecentActivityViewModel;
import com.smart.tutor.frontend.viewmodel.SidebarViewModel;
import com.smart.tutor.frontend.viewmodel.WorkspaceViewModel;
import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.model.Student;
import com.smart.tutor.model.TutorHistory;
import com.smart.tutor.repository.LessonHistoryRepository;
import com.smart.tutor.repository.StudentRepository;
import com.smart.tutor.repository.TutorHistoryRepository;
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
class WorkspaceFrontendControllerTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private LessonHistoryRepository lessonHistoryRepository;
    @Mock
    private TutorHistoryRepository tutorHistoryRepository;
    @Mock
    private StudentFrontendMapper studentMapper;
    @Mock
    private WorkspaceAssembler workspaceAssembler;

    private WorkspaceFrontendController controller;

    @BeforeEach
    void setUp() {
        controller = new WorkspaceFrontendController(studentRepository, lessonHistoryRepository,
                tutorHistoryRepository, studentMapper, workspaceAssembler);
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setId(id);
        student.setName("Grace Hopper");
        return student;
    }

    @Test
    void workspaceReturns200WithTheAssembledViewModel() {
        Long studentId = 7L;
        Student student = student(studentId);
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));

        StudentProfileDTO profileDto = new StudentProfileDTO(studentId, "Grace Hopper", "grace@example.com",
                "CODING", "Java", null);
        when(studentMapper.toProfileDto(student)).thenReturn(profileDto);

        List<LessonHistory> lessonHistory = List.of(new LessonHistory());
        List<TutorHistory> tutorHistory = List.of(new TutorHistory());
        when(lessonHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(lessonHistory);
        when(tutorHistoryRepository.findByStudentIdOrderByCreatedAtDesc(studentId)).thenReturn(tutorHistory);

        WorkspaceViewModel expected = new WorkspaceViewModel(profileDto, new SidebarViewModel(List.of(), 0),
                new RecentActivityViewModel(List.of()), new QuickActionsViewModel(List.of()));
        when(workspaceAssembler.assemble(profileDto, lessonHistory, tutorHistory)).thenReturn(expected);

        ResponseEntity<ApiResponse<WorkspaceViewModel>> response = controller.workspace(studentId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().data()).isEqualTo(expected);
    }

    @Test
    void workspaceThrows404WhenStudentDoesNotExist() {
        when(studentRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.workspace(404L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Student not found");
    }
}
