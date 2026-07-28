package com.smart.tutor.academicanalytics;

import com.smart.tutor.model.AcademicAnalyticsSnapshot;
import com.smart.tutor.repository.AcademicAnalyticsSnapshotRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcademicAnalyticsSnapshotService {

    private final AcademicAnalyticsSnapshotRepository repository;

    public AcademicAnalyticsSnapshotService(AcademicAnalyticsSnapshotRepository repository) {
        this.repository = repository;
    }

    public AcademicAnalyticsSnapshot record(AcademicAnalyticsReport report) {
        AcademicAnalyticsSnapshot snapshot = new AcademicAnalyticsSnapshot();
        snapshot.setSnapshotId(report.reportId());
        snapshot.setScopeType(report.scopeType().name());
        snapshot.setScopeId(report.scopeId());
        snapshot.setStudentCount(report.kpis().studentCount());
        snapshot.setAverageMastery(report.kpis().averageMastery());
        snapshot.setAverageEngagement(report.kpis().averageEngagement());
        snapshot.setAverageAccuracy(report.kpis().averageAccuracy());
        snapshot.setAttendanceRate(report.attendance() == null ? null : report.attendance().attendanceRate());
        snapshot.setAtRiskCount((int) report.kpis().atRiskCount());
        snapshot.setGeneratedAt(report.generatedAt());
        return repository.save(snapshot);
    }

    public List<AcademicAnalyticsSnapshot> forScope(String scopeType, Long scopeId) {
        return repository.findByScopeTypeAndScopeIdOrderByCreatedAtDesc(scopeType, scopeId);
    }

    public List<AcademicAnalyticsSnapshot> recent() {
        return repository.findTop100ByOrderByCreatedAtDesc();
    }
}
