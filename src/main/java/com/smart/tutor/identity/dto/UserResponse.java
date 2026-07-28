package com.smart.tutor.identity.dto;

import com.smart.tutor.identity.model.User;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Shape here is deliberately matched to the frontend's `AuthUser` type
 * (src/types/auth.types.ts): id / email / fullName / role (lowercase) /
 * createdAt+updatedAt (ISO strings, required by the frontend's Timestamped
 * type). Do not rename these fields without updating the frontend too.
 */
public class UserResponse {

    private Long id;
    private String email;
    private String fullName;
    private String role;
    private String avatarUrl;
    private String createdAt;
    private String updatedAt;

    public UserResponse() {}

    public static UserResponse from(User user) {
        UserResponse dto = new UserResponse();
        dto.id = user.getId();
        dto.email = user.getEmail();
        dto.fullName = (user.getFirstName() + " " + user.getLastName()).trim();
        // Frontend UserRole is "student" | "teacher" | "admin"; backend Role
        // also has PARENT, which the frontend doesn't yet have a UI for.
        dto.role = user.getRole().name().toLowerCase();
        dto.avatarUrl = null;
        dto.createdAt = toIso(user.getCreatedAt());
        dto.updatedAt = toIso(user.getUpdatedAt());
        return dto;
    }

    private static String toIso(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.atOffset(ZoneOffset.UTC).toString();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
}
