package com.ahmedmedhat.course_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateSectionRequest(

        @NotBlank(message = "Section title is required")
        String title,

        String description,

        @NotNull(message = "Section order is required")
        @Positive(message = "Section order must be positive")
        Integer sectionOrder

)
{}
