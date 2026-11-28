package com.ahmedmedhat.course_management_system.dto;

import java.time.LocalDateTime;

public record LessonResponse(
        Long id,
        String title,
        String content,
        String videoUrl,
        Integer durationMinutes,
        Integer lessonOrder,
        Long sectionId,
        LocalDateTime createdAt
)
{}
