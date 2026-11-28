
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.CourseSummaryResponse;
import com.ahmedmedhat.course_management_system.dto.EnrollmentResponse;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.EnrollmentService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EnrollmentControllerTest {

    private MockMvc mockMvc;
    private EnrollmentService enrollmentService;

    private final String studentEmail = "student@test.com";
    private final String instructorEmail = "instructor@test.com";

    private EnrollmentResponse sampleEnrollment;

    @BeforeEach
    void setUp() {

        enrollmentService = mock(EnrollmentService.class);

        EnrollmentController controller =
                new EnrollmentController(enrollmentService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver()
                )
                .build();

        CourseSummaryResponse course = new CourseSummaryResponse(
                10L,
                "Java Programming",
                new BigDecimal("500.00"),
                "Ahmed Instructor"
        );

        sampleEnrollment = new EnrollmentResponse(
                1L,
                5L,
                10L,
                course,
                LocalDateTime.of(2026, 1, 1, 10, 0)
        );

        setAuthenticatedUser(studentEmail, "STUDENT");
    }

    private void setAuthenticatedUser(String email, String role) {

        UserDetails principal = User.withUsername(email)
                .password("password")
                .roles(role)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // 1. Student enrolls in a course successfully

    @Test
    void studentCanEnrollInCourse() throws Exception {

        when(enrollmentService.createEnrollment(studentEmail, 10L))
                .thenReturn(sampleEnrollment);

        mockMvc.perform(post("/api/enrollments")
                        .param("courseId", "10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.studentId").value(5))
                .andExpect(jsonPath("$.courseId").value(10))
                .andExpect(jsonPath("$.course.title")
                        .value("Java Programming"))
                .andExpect(jsonPath("$.course.price").value(500.00))
                .andExpect(jsonPath("$.course.instructorName")
                        .value("Ahmed Instructor"));

        verify(enrollmentService).createEnrollment(
                studentEmail,
                10L
        );
    }

    // 2. Student retrieves their enrollments

    @Test
    void studentCanGetOwnEnrollments() throws Exception {

        when(enrollmentService.getEnrollmentsByStudentEmail(studentEmail))
                .thenReturn(List.of(sampleEnrollment));

        mockMvc.perform(get("/api/enrollments/my-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].courseId").value(10))
                .andExpect(jsonPath("$[0].course.title")
                        .value("Java Programming"));

        verify(enrollmentService)
                .getEnrollmentsByStudentEmail(studentEmail);
    }

    // 3. Instructor retrieves enrollments for a course

    @Test
    void instructorCanGetCourseEnrollments() throws Exception {

        setAuthenticatedUser(instructorEmail, "INSTRUCTOR");

        when(enrollmentService.getEnrollmentsByCourseId(
                10L,
                instructorEmail
        )).thenReturn(List.of(sampleEnrollment));

        mockMvc.perform(get("/api/enrollments/courses/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentId").value(5))
                .andExpect(jsonPath("$[0].courseId").value(10));

        verify(enrollmentService).getEnrollmentsByCourseId(
                10L,
                instructorEmail
        );
    }

    // 4. Student unenrolls successfully

    @Test
    void studentCanUnenrollFromCourse() throws Exception {

        doNothing().when(enrollmentService)
                .deleteEnrollment(studentEmail, 10L);

        mockMvc.perform(delete("/api/enrollments/courses/10"))
                .andExpect(status().isNoContent());

        verify(enrollmentService).deleteEnrollment(
                studentEmail,
                10L
        );
    }

    // 5. Missing courseId is rejected

    @Test
    void enrollmentRejectsMissingCourseId() throws Exception {

        mockMvc.perform(post("/api/enrollments"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(enrollmentService);
    }

    // 6. Empty enrollment list

    @Test
    void getOwnEnrollmentsReturnsEmptyList() throws Exception {

        when(enrollmentService.getEnrollmentsByStudentEmail(studentEmail))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/enrollments/my-enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(enrollmentService)
                .getEnrollmentsByStudentEmail(studentEmail);
    }
}
