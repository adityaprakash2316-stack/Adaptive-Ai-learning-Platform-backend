package com.smart.tutor.repository;

import com.smart.tutor.model.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByClassroomId(Long classroomId);

    List<AttendanceRecord> findByStudentIdAndClassroomId(Long studentId, Long classroomId);

    List<AttendanceRecord> findByClassroomIdAndSessionDateBetween(Long classroomId, LocalDate from, LocalDate to);
}
