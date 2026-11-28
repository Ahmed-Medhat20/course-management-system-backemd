package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.CourseProgressResponse;
import com.ahmedmedhat.course_management_system.dto.LessonProgressResponse;
import com.ahmedmedhat.course_management_system.service.LessonProgressService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@Tag(name = "Lesson Progress", description = "Student learning progress APIs")
@SecurityRequirement(name = "bearerAuth")
public class LessonProgressController {

    private final LessonProgressService progressService;

    public LessonProgressController(
            LessonProgressService progressService
    ) {
        this.progressService = progressService;

    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/lessons/{lessonId}/complete")
    public ResponseEntity<LessonProgressResponse> completeLesson(
            @PathVariable Long lessonId,
           @AuthenticationPrincipal UserDetails currentUser) {

        return ResponseEntity.ok(
                progressService.markLessonCompleted(
                        currentUser.getUsername(),
                        lessonId
                )
        );
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<CourseProgressResponse> getCourseProgress(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserDetails currentUser) {

        return ResponseEntity.ok(
                progressService.getCourseProgress(
                        currentUser.getUsername(),
                        courseId
                )
        );
    }
}
