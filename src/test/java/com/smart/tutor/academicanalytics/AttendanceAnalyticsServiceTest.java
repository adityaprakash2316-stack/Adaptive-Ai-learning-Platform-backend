package com.smart.tutor.academicanalytics;

import com.smart.tutor.model.AttendanceRecord;
import com.smart.tutor.repository.AttendanceRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceAnalyticsServiceTest {

    @Mock private AttendanceRecordRepository repository;

    @Test
    void computesAttendanceRateAndFlagsChronicAbsence() {
        List<AttendanceRecord> records = List.of(
                record(1L, true), record(1L, true), record(1L, false),
                record(2L, false), record(2L, false), record(2L, true));
        when(repository.findByClassroomId(10L)).thenReturn(records);

        AttendanceAnalyticsService service = new AttendanceAnalyticsService(repository);
        AttendanceInsight result = service.analyze(10L);

        assertThat(result.sessionsRecorded()).isEqualTo(6);
        assertThat(result.attendanceRate()).isEqualTo(0.5);
        assertThat(result.chronicAbsenceStudentIds()).containsExactly(2L);
    }

    @Test
    void returnsEmptyWhenNoRecords() {
        when(repository.findByClassroomId(99L)).thenReturn(List.of());
        AttendanceAnalyticsService service = new AttendanceAnalyticsService(repository);
        assertThat(service.analyze(99L).sessionsRecorded()).isZero();
    }

    private static AttendanceRecord record(Long studentId, boolean present) {
        AttendanceRecord r = new AttendanceRecord();
        r.setStudentId(studentId);
        r.setClassroomId(10L);
        r.setSessionDate(LocalDate.now());
        r.setPresent(present);
        r.setMinutesAttended(present ? 45 : null);
        return r;
    }
}
