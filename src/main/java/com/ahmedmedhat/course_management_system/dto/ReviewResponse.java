package com.ahmedmedhat.course_management_system.dto;

import java.time.LocalDateTime;

public record ReviewResponse(

        Long id,
        Integer rating,
        String comment,
        Long studentId,
        Long courseId,
        LocalDateTime reviewedAt
) {
}
