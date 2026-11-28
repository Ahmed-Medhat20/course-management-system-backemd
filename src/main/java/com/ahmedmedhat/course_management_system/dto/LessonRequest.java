package com.ahmedmedhat.course_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LessonRequest(

        @NotBlank(message = "title is required")
        String title,


        String  content,

        String videoUrl,

        @Positive(message = "Duration must be positive")
        Integer durationMinutes,

        @NotNull(message = "Lesson order is required")
        @Positive(message = "Lesson order must be positive")
        Integer lessonOrder,

        @NotNull(message = "Section id is required")
        @Positive(message = "Section id must be positive")
        Long sectionId
)
{}
