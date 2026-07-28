package com.smart.tutor.academicanalytics;

import java.util.List;
import java.util.Objects;

public record AttendanceInsight(Long classroomId, int sessionsRecorded, double attendanceRate,
                                 double averageMinutesAttended, List<Long> chronicAbsenceStudentIds) {

    public AttendanceInsight {
        chronicAbsenceStudentIds = chronicAbsenceStudentIds == null ? List.of() : List.copyOf(chronicAbsenceStudentIds);
        attendanceRate = Math.max(0.0, Math.min(1.0, attendanceRate));
    }

    public static AttendanceInsight empty(Long classroomId) {
        return new AttendanceInsight(classroomId, 0, 0.0, 0.0, List.of());
    }
}
