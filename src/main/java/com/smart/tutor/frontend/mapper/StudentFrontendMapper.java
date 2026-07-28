package com.smart.tutor.frontend.mapper;

import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.model.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentFrontendMapper {

    public StudentProfileDTO toProfileDto(Student student) {
        return new StudentProfileDTO(student.getId(), student.getName(), student.getEmail(),
                student.getLearningStyle(), student.getPreferredLanguage(), student.getFavoriteExampleDomain());
    }
}
