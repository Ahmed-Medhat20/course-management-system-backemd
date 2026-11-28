package com.ahmedmedhat.course_management_system.dto;

import java.time.LocalDateTime;

public record EnrollmentResponse(

        Long id,
        Long studentId,
        Long courseId,
        CourseSummaryResponse course,
        LocalDateTime createdAt
)
{}
