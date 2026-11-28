package com.ahmedmedhat.course_management_system.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UserResponse user
) {
}
