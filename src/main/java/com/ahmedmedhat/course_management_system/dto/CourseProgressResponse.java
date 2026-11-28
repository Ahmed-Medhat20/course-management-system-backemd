package com.ahmedmedhat.course_management_system.dto;

public record CourseProgressResponse(
        Long courseId,
        long totalLessons,
        long completedLessons,
        double progressPercentage
)
{}
