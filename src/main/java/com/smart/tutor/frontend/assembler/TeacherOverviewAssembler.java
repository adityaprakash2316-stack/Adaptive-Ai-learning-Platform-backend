package com.smart.tutor.frontend.assembler;

import com.smart.tutor.dto.TeacherDashboardResponse;
import com.smart.tutor.frontend.dto.teacher.AtRiskStudentDTO;
import com.smart.tutor.frontend.dto.teacher.TeacherOverviewDTO;
import com.smart.tutor.model.Student;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class TeacherOverviewAssembler {

    public TeacherOverviewDTO assembleOverview(TeacherDashboardResponse dashboard) {
        int atRiskCount = dashboard.getAtRiskStudentIds() == null ? 0 : dashboard.getAtRiskStudentIds().size();
        return new TeacherOverviewDTO(dashboard.getMostFailedConcepts(), dashboard.getMostCommonMisconceptions(),
                atRiskCount, dashboard.getAverageMasteryAcrossStudents(), dashboard.getAverageHintUsage(),
                dashboard.getAiRecommendations());
    }

    public List<AtRiskStudentDTO> assembleAtRiskStudents(TeacherDashboardResponse dashboard,
                                                           Map<Long, Student> studentsById) {
        List<Long> atRiskIds = dashboard.getAtRiskStudentIds();
        if (atRiskIds == null) {
            return List.of();
        }
        return atRiskIds.stream()
                .map(studentsById::get)
                .filter(java.util.Objects::nonNull)
                .map(student -> new AtRiskStudentDTO(student.getId(), student.getName(), student.getEmail()))
                .toList();
    }
}
