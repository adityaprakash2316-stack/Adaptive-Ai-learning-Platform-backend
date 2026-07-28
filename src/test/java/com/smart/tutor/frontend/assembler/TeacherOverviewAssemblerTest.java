package com.smart.tutor.frontend.assembler;

import com.smart.tutor.dto.TeacherDashboardResponse;
import com.smart.tutor.frontend.dto.teacher.AtRiskStudentDTO;
import com.smart.tutor.frontend.dto.teacher.TeacherOverviewDTO;
import com.smart.tutor.model.Student;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TeacherOverviewAssemblerTest {

    private final TeacherOverviewAssembler assembler = new TeacherOverviewAssembler();

    private TeacherDashboardResponse dashboard() {
        TeacherDashboardResponse dashboard = new TeacherDashboardResponse();
        dashboard.setMostFailedConcepts(List.of("recursion"));
        dashboard.setMostCommonMisconceptions(List.of("off-by-one errors"));
        dashboard.setAtRiskStudentIds(List.of(1L, 2L));
        dashboard.setAverageMasteryAcrossStudents(55.0);
        dashboard.setAverageHintUsage(4.2);
        dashboard.setAiRecommendations("Focus on recursion fundamentals.");
        return dashboard;
    }

    private Student student(Long id, String name, String email) {
        Student student = new Student();
        student.setId(id);
        student.setName(name);
        student.setEmail(email);
        return student;
    }

    @Test
    void assemblesOverviewFromTheLegacyDashboard() {
        TeacherOverviewDTO overview = assembler.assembleOverview(dashboard());

        assertThat(overview.mostFailedConcepts()).containsExactly("recursion");
        assertThat(overview.mostCommonMisconceptions()).containsExactly("off-by-one errors");
        assertThat(overview.atRiskStudentCount()).isEqualTo(2);
        assertThat(overview.averageMasteryAcrossStudents()).isEqualTo(55.0);
        assertThat(overview.aiRecommendations()).isEqualTo("Focus on recursion fundamentals.");
    }

    @Test
    void resolvesAtRiskStudentIdsIntoStudentCards() {
        Map<Long, Student> studentsById = Map.of(
                1L, student(1L, "Ada Lovelace", "ada@example.com"),
                2L, student(2L, "Alan Turing", "alan@example.com"));

        List<AtRiskStudentDTO> atRisk = assembler.assembleAtRiskStudents(dashboard(), studentsById);

        assertThat(atRisk).hasSize(2);
        assertThat(atRisk).extracting(AtRiskStudentDTO::name)
                .containsExactlyInAnyOrder("Ada Lovelace", "Alan Turing");
    }

    @Test
    void skipsIdsThatCannotBeResolvedToAStudent() {
        List<AtRiskStudentDTO> atRisk = assembler.assembleAtRiskStudents(dashboard(), Map.of());

        assertThat(atRisk).isEmpty();
    }
}
