package com.ahmedmedhat.course_management_system.dto;

import java.math.BigDecimal;

public record CourseSummaryResponse(
        Long id,
        String title,
        BigDecimal price,
        String instructorName
)
{}


