package com.smart.tutor.frontend.dto.student;

public record StudentProfileDTO(Long studentId, String name, String email, String learningStyle,
                                 String preferredLanguage, String favoriteExampleDomain) {
}
