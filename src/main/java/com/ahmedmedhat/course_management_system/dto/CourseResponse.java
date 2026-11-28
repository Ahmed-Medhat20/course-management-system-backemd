package com.ahmedmedhat.course_management_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CourseResponse(

        Long id,
        String title,
        String description,
        BigDecimal price,
        Long instructorId,
        String instructorName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
)
{}
