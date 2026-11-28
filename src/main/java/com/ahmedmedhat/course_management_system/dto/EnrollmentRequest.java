package com.ahmedmedhat.course_management_system.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EnrollmentRequest(

        @NotNull(message = "Student id is required")
        @Positive(message = "Student id must be positive")
        Long studentId,

        @NotNull(message = "Course id is required")
        @Positive(message = "Course id must be positive")
        Long courseId
)
{}
