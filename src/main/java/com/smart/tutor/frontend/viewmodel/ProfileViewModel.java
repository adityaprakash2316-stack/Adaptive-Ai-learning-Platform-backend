package com.smart.tutor.frontend.viewmodel;

import com.smart.tutor.frontend.dto.student.StudentProfileDTO;
import com.smart.tutor.frontend.dto.student.StudentSettingsDTO;

public record ProfileViewModel(StudentProfileDTO profile, StudentSettingsDTO settings) {
}
