package com.ahmedmedhat.course_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SectionRequest(
        @NotBlank(message = "Section title is required")
        String title,

        String description,

        @NotNull(message = "Section order is required")
        @Positive(message = "Section order must be positive")
        Integer sectionOrder,

        @NotNull(message = "Course id is required")
        @Positive(message = "Course id must be positive")
        Long courseId
)
{}
