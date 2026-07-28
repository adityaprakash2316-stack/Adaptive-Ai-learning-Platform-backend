package com.smart.tutor.repository;

import com.smart.tutor.model.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    List<Classroom> findByCourseId(Long courseId);

    List<Classroom> findByTeacherName(String teacherName);
}
