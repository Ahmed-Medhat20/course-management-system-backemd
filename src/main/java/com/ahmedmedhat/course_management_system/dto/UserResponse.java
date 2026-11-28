package com.ahmedmedhat.course_management_system.dto;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String role
)
{}
