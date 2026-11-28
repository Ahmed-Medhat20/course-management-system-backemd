package com.ahmedmedhat.course_management_system.dto;

import java.time.LocalDateTime;

public record SectionResponse(

        Long id,
        String title,
        String description,
        Integer SectionOrder,
        Long courseId,
        LocalDateTime createdAt
)
{}
