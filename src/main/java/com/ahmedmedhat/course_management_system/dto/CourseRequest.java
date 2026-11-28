package com.ahmedmedhat.course_management_system.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "Course title is required")
        String title,

        @NotBlank(message = "Course description is required")
        String description,

        @NotNull(message = "Course price is required")
        @DecimalMin(value = "0.0", message = "Price can't be negative")
        BigDecimal price,

        @NotNull(message = "Instructor id is required")
        @Positive(message = "Instructor id has to be positive")
        Long instructorId

) {

}
