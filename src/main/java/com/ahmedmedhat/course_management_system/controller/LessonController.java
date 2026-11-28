package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.LessonRequest;
import com.ahmedmedhat.course_management_system.dto.LessonResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateLessonRequest;
import com.ahmedmedhat.course_management_system.entity.Lesson;
import com.ahmedmedhat.course_management_system.service.LessonService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@Tag(name = "Lessons", description = "Lesson management APIs")
@SecurityRequirement(name = "bearerAuth")
public class LessonController {

    LessonService lessonService;
    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<LessonResponse> addLesson(
            @Valid @RequestBody LessonRequest lessonRequest,
            @AuthenticationPrincipal UserDetails currentUser) {

        LessonResponse response = lessonService.createLesson(lessonRequest,currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping("/bulk")
    public ResponseEntity<List<LessonResponse>> addMultipleLessons(
            @Valid @RequestBody List<LessonRequest> lessonRequests,
            @AuthenticationPrincipal UserDetails currentUser)
    {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(lessonService.createMultipleLessons(lessonRequests,currentUser.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonResponse> getLessonById(@PathVariable Long id) {

        return ResponseEntity.ok(lessonService.findLessonById(id));
    }

    @GetMapping("/section/{sectionId}")
    public ResponseEntity<List<LessonResponse>> getLessonBySectionId(
            @PathVariable Long sectionId) {

        return ResponseEntity.ok(lessonService.findAllBySectionId(sectionId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<LessonResponse> updateLesson(
            @Valid @RequestBody UpdateLessonRequest lessonRequest, @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {

        return ResponseEntity.ok(lessonService.updateLesson(id, lessonRequest,currentUser.getUsername()));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id,
                                             @AuthenticationPrincipal UserDetails currentUser) {

        lessonService.deleteLesson(id, currentUser.getUsername());

        return ResponseEntity.noContent().build();
    }
}
