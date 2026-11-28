
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.CourseProgressResponse;
import com.ahmedmedhat.course_management_system.dto.LessonProgressResponse;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.LessonProgressService;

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

class LessonProgressControllerTest {

    private LessonProgressService progressService;
    private MockMvc mockMvc;

    private final String studentEmail = "student@test.com";

    @BeforeEach
    void setUp() {

        progressService = mock(LessonProgressService.class);

        LessonProgressController controller =
                new LessonProgressController(progressService);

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

    @Test
    void completeLessonReturnsProgressResponse() throws Exception {

        LessonProgressResponse response = new LessonProgressResponse(
                15L,
                true,
                LocalDateTime.of(2026, 1, 1, 12, 0)
        );

        when(progressService.markLessonCompleted(studentEmail, 15L))
                .thenReturn(response);

        mockMvc.perform(post("/api/progress/lessons/15/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonId").value(15))
                .andExpect(jsonPath("$.completed").value(true))
                .andExpect(jsonPath("$.completedAt").exists());

        verify(progressService).markLessonCompleted(studentEmail, 15L);
    }

    @Test
    void getCourseProgressReturnsCorrectProgress() throws Exception {

        CourseProgressResponse response = new CourseProgressResponse(
                10L,
                20,
                5,
                25.0
        );

        when(progressService.getCourseProgress(studentEmail, 10L))
                .thenReturn(response);

        mockMvc.perform(get("/api/progress/courses/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(10))
                .andExpect(jsonPath("$.totalLessons").value(20))
                .andExpect(jsonPath("$.completedLessons").value(5))
                .andExpect(jsonPath("$.progressPercentage").value(25.0));

        verify(progressService).getCourseProgress(studentEmail, 10L);
    }

    @Test
    void completeLessonReturnsBadRequestWhenServiceRejectsRequest()
            throws Exception {

        when(progressService.markLessonCompleted(studentEmail, 15L))
                .thenThrow(new BadRequestException("Student is not enrolled"));

        mockMvc.perform(post("/api/progress/lessons/15/complete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Student is not enrolled"));

        verify(progressService).markLessonCompleted(studentEmail, 15L);
    }

    @Test
    void getCourseProgressReturnsBadRequestWhenStudentIsNotEnrolled()
            throws Exception {

        when(progressService.getCourseProgress(studentEmail, 10L))
                .thenThrow(new BadRequestException("Student is not enrolled"));

        mockMvc.perform(get("/api/progress/courses/10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Student is not enrolled"));

        verify(progressService).getCourseProgress(studentEmail, 10L);
    }
}
