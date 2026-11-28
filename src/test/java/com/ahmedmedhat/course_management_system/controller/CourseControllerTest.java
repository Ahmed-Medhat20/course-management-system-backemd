package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.CourseRequest;
import com.ahmedmedhat.course_management_system.dto.CourseResponse;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.CourseService;



import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CourseControllerTest {

    private MockMvc mockMvc;

    private CourseService courseService;

    private LocalValidatorFactoryBean validator;

    private final String instructorEmail = "instructor@test.com";

    private CourseResponse sampleCourse;

    @BeforeEach
    void setUp() {

        courseService = mock(CourseService.class);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        CourseController controller = new CourseController(courseService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver(),
                        new PageableHandlerMethodArgumentResolver()
                )
                .build();

        UserDetails principal = User.withUsername(instructorEmail)
                .password("password")
                .roles("INSTRUCTOR")
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        principal.getAuthorities()
                )
        );

        sampleCourse = new CourseResponse(
                1L,
                "Java Programming",
                "Learn Java from scratch",
                new BigDecimal("500.00"),
                2L,
                "Ahmed Instructor",
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDateTime.of(2026, 1, 1, 10, 0)
        );
    }

    @AfterEach
    void tearDown() {

        SecurityContextHolder.clearContext();

        if (validator != null) {
            validator.close();
        }
    }

    // 1. Create course successfully

    @Test
    void instructorCanCreateCourse() throws Exception {

        when(courseService.createCourse(
                any(CourseRequest.class),
                eq(instructorEmail)
        )).thenReturn(sampleCourse);

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Java Programming",
                                    "description": "Learn Java from scratch",
                                    "price": 500.00,
                                    "instructorId": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Programming"))
                .andExpect(jsonPath("$.description")
                        .value("Learn Java from scratch"))
                .andExpect(jsonPath("$.price").value(500.00))
                .andExpect(jsonPath("$.instructorId").value(2));

        verify(courseService).createCourse(
                any(CourseRequest.class),
                eq(instructorEmail)
        );
    }

    // 2. Get course by ID successfully

    @Test
    void getCourseByIdReturnsCourse() throws Exception {

        when(courseService.findCourseById(1L))
                .thenReturn(sampleCourse);

        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Programming"))
                .andExpect(jsonPath("$.instructorName")
                        .value("Ahmed Instructor"));

        verify(courseService).findCourseById(1L);
    }

    // 3. Update course successfully

    @Test
    void instructorCanUpdateCourse() throws Exception {

        when(courseService.updateCourseById(
                eq(1L),
                any(CourseRequest.class),
                eq(instructorEmail)
        )).thenReturn(sampleCourse);

        mockMvc.perform(put("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Advanced Java",
                                    "description": "Advanced Java concepts",
                                    "price": 700.00,
                                    "instructorId": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Programming"));

        verify(courseService).updateCourseById(
                eq(1L),
                any(CourseRequest.class),
                eq(instructorEmail)
        );
    }

    // 4. Delete course successfully

    @Test
    void instructorCanDeleteCourse() throws Exception {

        doNothing().when(courseService)
                .deleteCourseById(1L, instructorEmail);

        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isNoContent());

        verify(courseService).deleteCourseById(
                1L,
                instructorEmail
        );
    }

    // 5. Search courses successfully

    @Test
    void searchCoursesReturnsFilteredResults() throws Exception {

        PageImpl<CourseResponse> coursePage =
                new PageImpl<>(
                        List.of(sampleCourse),
                        PageRequest.of(0, 10),
                        1
                );

        when(courseService.searchCourses(
                eq("Java"),
                eq(2L),
                eq(new BigDecimal("100")),
                eq(new BigDecimal("500")),
                any(Pageable.class)
        )).thenReturn(coursePage);

        mockMvc.perform(get("/api/courses")
                        .param("title", "Java")
                        .param("instructorId", "2")
                        .param("minPrice", "100")
                        .param("maxPrice", "500")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title")
                        .value("Java Programming"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10));

        verify(courseService).searchCourses(
                eq("Java"),
                eq(2L),
                eq(new BigDecimal("100")),
                eq(new BigDecimal("500")),
                any(Pageable.class)
        );
    }

    // 6. Reject invalid course request

    @Test
    void createCourseRejectsInvalidRequest() throws Exception {

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "description": "",
                                    "price": -100,
                                    "instructorId": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verifyNoInteractions(courseService);
    }

    // 7. Reject course request with missing fields

    @Test
    void createCourseRejectsMissingFields() throws Exception {

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Java Programming"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(courseService);
    }
}