package com.ahmedmedhat.course_management_system.dto;

import java.time.LocalDateTime;

public record LessonProgressResponse(
        Long lessonId,
        boolean completed,
        LocalDateTime completedAt
)
{}