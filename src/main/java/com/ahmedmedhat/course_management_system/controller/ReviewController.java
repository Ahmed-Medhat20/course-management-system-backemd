package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.ReviewRequest;
import com.ahmedmedhat.course_management_system.dto.ReviewResponse;
import com.ahmedmedhat.course_management_system.service.ReviewService;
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
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Course review APIs")
@SecurityRequirement(name = "bearerAuth")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/courses/{courseId}")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long courseId, @Valid @RequestBody ReviewRequest reviewRequest,
            @AuthenticationPrincipal UserDetails currentUser) {

        ReviewResponse response = reviewService.submitReview(courseId,reviewRequest,currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PreAuthorize("hasRole('STUDENT')")
    @PutMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long reviewId, @Valid @RequestBody ReviewRequest reviewRequest,
            @AuthenticationPrincipal UserDetails currentUser) {

        ReviewResponse response = reviewService.updateReview(reviewId,reviewRequest,currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewResponse> findReviewById(@PathVariable Long reviewId) {

        return ResponseEntity.ok(reviewService.findById(reviewId));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<List<ReviewResponse>> getAllReviewsByCourse(@PathVariable Long courseId) {

        return ResponseEntity.ok(reviewService.findByCourseId(courseId));
    }

    @GetMapping("/students/{studentId}")
    public ResponseEntity<List<ReviewResponse>> getAllReviewsByStudentId(@PathVariable Long studentId) {

        return ResponseEntity.ok(reviewService.findByStudentId(studentId));
    }
    @PreAuthorize("hasRole('STUDENT')")
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId, @AuthenticationPrincipal UserDetails currentUser) {

        reviewService.deleteReview(reviewId,currentUser.getUsername());
        return ResponseEntity.noContent().build();
    }


}
