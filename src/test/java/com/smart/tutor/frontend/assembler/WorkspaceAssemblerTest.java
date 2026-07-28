package com.smart.tutor.frontend.assembler;

import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.mapper.RecentActivityFrontendMapper;
import com.smart.tutor.frontend.viewmodel.WorkspaceViewModel;
import com.smart.tutor.model.LessonHistory;
import com.smart.tutor.model.TutorHistory;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WorkspaceAssemblerTest {

    private final WorkspaceAssembler assembler = new WorkspaceAssembler(new RecentActivityFrontendMapper());

    private LessonHistory lessonHistory(String objective, LocalDateTime createdAt) {
        LessonHistory history = new LessonHistory();
        history.setStudentId(1L);
        history.setObjective(objective);
        history.setCreatedAt(createdAt);
        return history;
    }

    private TutorHistory tutorHistory(String finalStatus, double completion, LocalDateTime createdAt) {
        TutorHistory history = new TutorHistory();
        history.setStudentId(1L);
        history.setFinalStatus(finalStatus);
        history.setCompletionPercentage(completion);
        history.setCreatedAt(createdAt);
        return history;
    }

    @Test
    void mergesAndOrdersLessonAndTutorHistoryByMostRecentFirst() {
        Long studentId = 1L;
        StudentProfileDTO profile = new StudentProfileDTO(studentId, "Alan Turing", "alan@example.com", "THEORY",
                null, null);

        LocalDateTime now = LocalDateTime.now();
        List<LessonHistory> lessonHistory = List.of(lessonHistory("Intro to loops", now.minusHours(2)));
        List<TutorHistory> tutorHistory = List.of(tutorHistory("COMPLETED", 1.0, now.minusMinutes(10)));

        WorkspaceViewModel viewModel = assembler.assemble(profile, lessonHistory, tutorHistory);

        assertThat(viewModel.profile()).isEqualTo(profile);
        assertThat(viewModel.recentActivity().items()).hasSize(2);
        assertThat(viewModel.recentActivity().items().get(0).type()).isEqualTo("SESSION");
        assertThat(viewModel.recentActivity().items().get(1).type()).isEqualTo("LESSON");
        assertThat(viewModel.sidebar().items()).isNotEmpty();
        assertThat(viewModel.quickActions().actions()).isNotEmpty();
    }

    @Test
    void handlesEmptyHistoryGracefully() {
        StudentProfileDTO profile = new StudentProfileDTO(2L, "Barbara Liskov", "barbara@example.com", "CODING",
                "Java", null);

        WorkspaceViewModel viewModel = assembler.assemble(profile, List.of(), List.of());

        assertThat(viewModel.recentActivity().items()).isEmpty();
        assertThat(viewModel.sidebar().notificationCount()).isZero();
    }
}
