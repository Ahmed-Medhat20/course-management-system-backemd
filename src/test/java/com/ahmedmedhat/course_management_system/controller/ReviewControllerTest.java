
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.ReviewRequest;
import com.ahmedmedhat.course_management_system.dto.ReviewResponse;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.ReviewService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReviewControllerTest {

    private ReviewService reviewService;
    private MockMvc mockMvc;

    private final String studentEmail = "student@test.com";

    private final ReviewResponse sampleReview = new ReviewResponse(
            1L,
            5,
            "Excellent course",
            10L,
            20L,
            LocalDateTime.of(2026, 1, 1, 10, 0)
    );

    @BeforeEach
    void setUp() {

        reviewService = mock(ReviewService.class);

        ReviewController controller = new ReviewController(reviewService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver()
                )
                .build();

        var principal = User.withUsername(studentEmail)
                .password("encoded")
                .roles("STUDENT")
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // 1. Student can create a review

    @Test
    void studentCanCreateReview() throws Exception {

        when(reviewService.submitReview(
                20L,
                new ReviewRequest(5, "Excellent course"),
                studentEmail
        )).thenReturn(sampleReview);

        mockMvc.perform(post("/api/reviews/courses/20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "rating": 5,
                                    "comment": "Excellent course"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Excellent course"))
                .andExpect(jsonPath("$.studentId").value(10))
                .andExpect(jsonPath("$.courseId").value(20));

        verify(reviewService).submitReview(
                20L,
                new ReviewRequest(5, "Excellent course"),
                studentEmail
        );
    }

    // 2. Student can update a review

    @Test
    void studentCanUpdateReview() throws Exception {

        ReviewResponse updatedReview = new ReviewResponse(
                1L,
                4,
                "Very good course",
                10L,
                20L,
                LocalDateTime.of(2026, 1, 1, 10, 0)
        );

        when(reviewService.updateReview(
                1L,
                new ReviewRequest(4, "Very good course"),
                studentEmail
        )).thenReturn(updatedReview);

        mockMvc.perform(put("/api/reviews/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "rating": 4,
                                    "comment": "Very good course"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(4))
                .andExpect(jsonPath("$.comment").value("Very good course"));

        verify(reviewService).updateReview(
                1L,
                new ReviewRequest(4, "Very good course"),
                studentEmail
        );
    }

    // 3. Get a review by its ID

    @Test
    void getReviewByIdReturnsReview() throws Exception {

        when(reviewService.findById(1L)).thenReturn(sampleReview);

        mockMvc.perform(get("/api/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Excellent course"));

        verify(reviewService).findById(1L);
    }

    // 4. Get all reviews for a course

    @Test
    void getReviewsByCourseReturnsReviewList() throws Exception {

        when(reviewService.findByCourseId(20L))
                .thenReturn(List.of(sampleReview));

        mockMvc.perform(get("/api/reviews/courses/20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].rating").value(5))
                .andExpect(jsonPath("$[0].courseId").value(20));

        verify(reviewService).findByCourseId(20L);
    }

    // 5. Get all reviews written by a student

    @Test
    void getReviewsByStudentReturnsReviewList() throws Exception {

        when(reviewService.findByStudentId(10L))
                .thenReturn(List.of(sampleReview));

        mockMvc.perform(get("/api/reviews/students/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentId").value(10))
                .andExpect(jsonPath("$[0].comment").value("Excellent course"));

        verify(reviewService).findByStudentId(10L);
    }

    // 6. Student can delete their review

    @Test
    void studentCanDeleteReview() throws Exception {

        doNothing().when(reviewService)
                .deleteReview(1L, studentEmail);

        mockMvc.perform(delete("/api/reviews/1"))
                .andExpect(status().isNoContent());

        verify(reviewService).deleteReview(1L, studentEmail);
    }

    // 7. Rating must not exceed 5

    @Test
    void createReviewRejectsRatingAboveFive() throws Exception {

        mockMvc.perform(post("/api/reviews/courses/20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "rating": 6,
                                    "comment": "Invalid rating"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }

    // 8. Rating must not be less than 1

    @Test
    void createReviewRejectsRatingBelowOne() throws Exception {

        mockMvc.perform(post("/api/reviews/courses/20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "rating": 0,
                                    "comment": "Invalid rating"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }

    // 9. Empty review list

    @Test
    void getReviewsByCourseReturnsEmptyList() throws Exception {

        when(reviewService.findByCourseId(20L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/reviews/courses/20"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(reviewService).findByCourseId(20L);
    }
}
