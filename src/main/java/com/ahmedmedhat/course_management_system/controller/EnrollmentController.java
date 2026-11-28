package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.EnrollmentRequest;
import com.ahmedmedhat.course_management_system.dto.EnrollmentResponse;
import com.ahmedmedhat.course_management_system.entity.Enrollment;
import com.ahmedmedhat.course_management_system.service.EnrollmentService;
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
@RequestMapping("/api/enrollments")
@Tag(name = "Enrollments", description = "Student enrollment APIs")
@SecurityRequirement(name = "bearerAuth")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping
    public ResponseEntity<EnrollmentResponse> saveEnrollment(
            @RequestParam Long courseId, @AuthenticationPrincipal UserDetails currentUser){

        EnrollmentResponse response = enrollmentService.createEnrollment(currentUser.getUsername(),
                courseId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/my-enrollments")
    public ResponseEntity<List<EnrollmentResponse>> getEnrollmentsByStudentEmail(
            @AuthenticationPrincipal UserDetails currentUser){

        return ResponseEntity.
                ok(enrollmentService.getEnrollmentsByStudentEmail(currentUser.getUsername()));
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<List<EnrollmentResponse>> getEnrollmentsByCourseId(
            @PathVariable Long courseId,@AuthenticationPrincipal UserDetails currentUser){

        return ResponseEntity.ok(enrollmentService.getEnrollmentsByCourseId(
                courseId,currentUser.getUsername()));
    }
    @PreAuthorize("hasRole('STUDENT')")
    @DeleteMapping("/courses/{courseId}")
    public ResponseEntity<Void> deleteEnrollment(
            @AuthenticationPrincipal UserDetails currentUser ,@PathVariable Long courseId){

        enrollmentService.deleteEnrollment(currentUser.getUsername(),courseId);

        return ResponseEntity.noContent().build();
    }
}
