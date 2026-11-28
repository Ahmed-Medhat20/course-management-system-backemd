package com.ahmedmedhat.course_management_system.dto;

import com.ahmedmedhat.course_management_system.entity.Course;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReviewRequest(

        @Min(value = 1,message = "Reviews can't be less than one")
        @Max(value = 5,message = "Reviews can't be more than five")
        int rating,

        String comment
) {
}
