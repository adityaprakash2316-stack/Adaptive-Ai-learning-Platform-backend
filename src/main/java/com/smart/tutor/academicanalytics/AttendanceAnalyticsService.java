package com.smart.tutor.academicanalytics;

import com.smart.tutor.model.AttendanceRecord;
import com.smart.tutor.repository.AttendanceRecordRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AttendanceAnalyticsService {

    private static final double CHRONIC_ABSENCE_THRESHOLD = 0.6;

    private final AttendanceRecordRepository repository;

    public AttendanceAnalyticsService(AttendanceRecordRepository repository) {
        this.repository = repository;
    }

    public AttendanceInsight analyze(Long classroomId) {
        Objects.requireNonNull(classroomId, "classroomId");
        List<AttendanceRecord> records = repository.findByClassroomId(classroomId);
        return summarize(classroomId, records);
    }

    public AttendanceInsight analyze(List<Long> classroomIds) {
        Objects.requireNonNull(classroomIds, "classroomIds");
        List<AttendanceRecord> records = classroomIds.stream()
                .distinct()
                .flatMap(id -> repository.findByClassroomId(id).stream())
                .toList();
        return summarize(null, records);
    }

    private AttendanceInsight summarize(Long classroomId, List<AttendanceRecord> records) {
        if (records.isEmpty()) {
            return AttendanceInsight.empty(classroomId);
        }

        long present = records.stream().filter(AttendanceRecord::isPresent).count();
        double attendanceRate = (double) present / records.size();
        double avgMinutes = records.stream()
                .filter(AttendanceRecord::isPresent)
                .map(AttendanceRecord::getMinutesAttended)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average().orElse(0.0);

        Map<Long, List<AttendanceRecord>> byStudent = records.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getStudentId));

        List<Long> chronicAbsence = byStudent.entrySet().stream()
                .filter(e -> attendanceRateFor(e.getValue()) < CHRONIC_ABSENCE_THRESHOLD)
                .map(Map.Entry::getKey)
                .toList();

        return new AttendanceInsight(classroomId, records.size(), attendanceRate, avgMinutes, chronicAbsence);
    }

    private static double attendanceRateFor(List<AttendanceRecord> records) {
        long present = records.stream().filter(AttendanceRecord::isPresent).count();
        return records.isEmpty() ? 0.0 : (double) present / records.size();
    }
}
