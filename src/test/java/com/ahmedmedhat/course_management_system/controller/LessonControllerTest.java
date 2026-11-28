
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.LessonRequest;
import com.ahmedmedhat.course_management_system.dto.LessonResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateLessonRequest;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.LessonService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LessonControllerTest {

    private MockMvc mockMvc;
    private LessonService lessonService;
    private LocalValidatorFactoryBean validator;

    private final String instructorEmail = "instructor@test.com";

    private LessonResponse sampleLesson;

    @BeforeEach
    void setUp() {

        lessonService = mock(LessonService.class);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        LessonController controller =
                new LessonController(lessonService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .setCustomArgumentResolvers(
                        new AuthenticationPrincipalArgumentResolver()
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

        sampleLesson = new LessonResponse(
                1L,
                "Java Variables",
                "Introduction to variables",
                "https://example.com/video",
                15,
                1,
                10L,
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

    // 1. Create lesson successfully

    @Test
    void instructorCanCreateLesson() throws Exception {

        when(lessonService.createLesson(
                any(LessonRequest.class),
                eq(instructorEmail)
        )).thenReturn(sampleLesson);

        mockMvc.perform(post("/api/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Java Variables",
                                    "content": "Introduction to variables",
                                    "videoUrl": "https://example.com/video",
                                    "durationMinutes": 15,
                                    "lessonOrder": 1,
                                    "sectionId": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Variables"))
                .andExpect(jsonPath("$.content")
                        .value("Introduction to variables"))
                .andExpect(jsonPath("$.durationMinutes").value(15))
                .andExpect(jsonPath("$.lessonOrder").value(1))
                .andExpect(jsonPath("$.sectionId").value(10));

        verify(lessonService).createLesson(
                any(LessonRequest.class),
                eq(instructorEmail)
        );
    }

    // 2. Get lesson by ID

    @Test
    void getLessonByIdReturnsLesson() throws Exception {

        when(lessonService.findLessonById(1L))
                .thenReturn(sampleLesson);

        mockMvc.perform(get("/api/lessons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Variables"))
                .andExpect(jsonPath("$.sectionId").value(10));

        verify(lessonService).findLessonById(1L);
    }

    // 3. Get lessons by section ID

    @Test
    void getLessonsBySectionIdReturnsLessons() throws Exception {

        LessonResponse secondLesson = new LessonResponse(
                2L,
                "Java Data Types",
                "Understanding Java data types",
                "https://example.com/video2",
                20,
                2,
                10L,
                LocalDateTime.of(2026, 1, 2, 10, 0)
        );

        when(lessonService.findAllBySectionId(10L))
                .thenReturn(List.of(sampleLesson, secondLesson));

        mockMvc.perform(get("/api/lessons/section/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Java Variables"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Java Data Types"));

        verify(lessonService).findAllBySectionId(10L);
    }

    // 4. Update lesson successfully

    @Test
    void instructorCanUpdateLesson() throws Exception {

        LessonResponse updatedLesson = new LessonResponse(
                1L,
                "Advanced Java Variables",
                "Advanced explanation",
                "https://example.com/advanced",
                25,
                2,
                10L,
                LocalDateTime.of(2026, 1, 1, 10, 0)
        );

        when(lessonService.updateLesson(
                eq(1L),
                any(UpdateLessonRequest.class),
                eq(instructorEmail)
        )).thenReturn(updatedLesson);

        mockMvc.perform(put("/api/lessons/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Advanced Java Variables",
                                    "content": "Advanced explanation",
                                    "videoUrl": "https://example.com/advanced",
                                    "durationMinutes": 25,
                                    "lessonOrder": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Advanced Java Variables"))
                .andExpect(jsonPath("$.durationMinutes").value(25))
                .andExpect(jsonPath("$.lessonOrder").value(2));

        verify(lessonService).updateLesson(
                eq(1L),
                any(UpdateLessonRequest.class),
                eq(instructorEmail)
        );
    }

    // 5. Delete lesson successfully

    @Test
    void instructorCanDeleteLesson() throws Exception {

        doNothing().when(lessonService)
                .deleteLesson(1L, instructorEmail);

        mockMvc.perform(delete("/api/lessons/1"))
                .andExpect(status().isNoContent());

        verify(lessonService).deleteLesson(
                1L,
                instructorEmail
        );
    }

    // 6. Create multiple lessons successfully

    @Test
    void instructorCanCreateMultipleLessons() throws Exception {

        LessonResponse secondLesson = new LessonResponse(
                2L,
                "Java Data Types",
                "Understanding Java data types",
                "https://example.com/video2",
                20,
                2,
                10L,
                LocalDateTime.of(2026, 1, 2, 10, 0)
        );

        when(lessonService.createMultipleLessons(
                anyList(),
                eq(instructorEmail)
        )).thenReturn(List.of(sampleLesson, secondLesson));

        mockMvc.perform(post("/api/lessons/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [
                                    {
                                        "title": "Java Variables",
                                        "content": "Introduction to variables",
                                        "videoUrl": "https://example.com/video",
                                        "durationMinutes": 15,
                                        "lessonOrder": 1,
                                        "sectionId": 10
                                    },
                                    {
                                        "title": "Java Data Types",
                                        "content": "Understanding Java data types",
                                        "videoUrl": "https://example.com/video2",
                                        "durationMinutes": 20,
                                        "lessonOrder": 2,
                                        "sectionId": 10
                                    }
                                ]
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Java Variables"))
                .andExpect(jsonPath("$[1].title").value("Java Data Types"));

        verify(lessonService).createMultipleLessons(
                anyList(),
                eq(instructorEmail)
        );
    }

    // 7. Reject invalid lesson request

    @Test
    void createLessonRejectsInvalidRequest() throws Exception {

        mockMvc.perform(post("/api/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "content": "Invalid lesson",
                                    "videoUrl": "https://example.com/video",
                                    "durationMinutes": -5,
                                    "lessonOrder": 0,
                                    "sectionId": -10
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verifyNoInteractions(lessonService);
    }

    // 8. Reject update with invalid lesson order

    @Test
    void updateLessonRejectsInvalidRequest() throws Exception {

        mockMvc.perform(put("/api/lessons/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Java Variables",
                                    "content": "Introduction",
                                    "videoUrl": "https://example.com/video",
                                    "durationMinutes": 15,
                                    "lessonOrder": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(lessonService);
    }
}
