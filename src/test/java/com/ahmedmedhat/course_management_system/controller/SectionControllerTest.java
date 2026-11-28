
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.SectionRequest;
import com.ahmedmedhat.course_management_system.dto.SectionResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateSectionRequest;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.SectionService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SectionControllerTest {

    private MockMvc mockMvc;
    private SectionService sectionService;
    private LocalValidatorFactoryBean validator;

    private final String instructorEmail = "instructor@test.com";

    private SectionResponse sampleSection;

    @BeforeEach
    void setUp() {

        sectionService = mock(SectionService.class);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        SectionController controller =
                new SectionController(sectionService);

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

        sampleSection = new SectionResponse(
                1L,
                "Java Basics",
                "Introduction to Java",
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

    // 1. Create section successfully

    @Test
    void instructorCanCreateSection() throws Exception {

        when(sectionService.createSection(
                any(SectionRequest.class),
                eq(instructorEmail)
        )).thenReturn(sampleSection);

        mockMvc.perform(post("/api/sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Java Basics",
                                    "description": "Introduction to Java",
                                    "sectionOrder": 1,
                                    "courseId": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Basics"))
                .andExpect(jsonPath("$.description")
                        .value("Introduction to Java"))
                .andExpect(jsonPath("$.courseId").value(10));

        verify(sectionService).createSection(
                any(SectionRequest.class),
                eq(instructorEmail)
        );
    }

    // 2. Get section by ID

    @Test
    void getSectionByIdReturnsSection() throws Exception {

        when(sectionService.getSection(1L))
                .thenReturn(sampleSection);

        mockMvc.perform(get("/api/sections/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Basics"))
                .andExpect(jsonPath("$.courseId").value(10));

        verify(sectionService).getSection(1L);
    }

    // 3. Get all sections belonging to a course

    @Test
    void getSectionsByCourseIdReturnsSections() throws Exception {

        SectionResponse secondSection = new SectionResponse(
                2L,
                "Object Oriented Programming",
                "OOP concepts",
                2,
                10L,
                LocalDateTime.of(2026, 1, 2, 10, 0)
        );

        when(sectionService.getSectionsByCourseId(10L))
                .thenReturn(List.of(sampleSection, secondSection));

        mockMvc.perform(get("/api/sections/courses/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Java Basics"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title")
                        .value("Object Oriented Programming"));

        verify(sectionService).getSectionsByCourseId(10L);
    }

    // 4. Update section successfully

    @Test
    void instructorCanUpdateSection() throws Exception {

        SectionResponse updatedSection = new SectionResponse(
                1L,
                "Advanced Java",
                "Advanced Java concepts",
                2,
                10L,
                LocalDateTime.of(2026, 1, 1, 10, 0)
        );

        when(sectionService.updateSection(
                eq(1L),
                any(UpdateSectionRequest.class),
                eq(instructorEmail)
        )).thenReturn(updatedSection);

        mockMvc.perform(put("/api/sections/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Advanced Java",
                                    "description": "Advanced Java concepts",
                                    "sectionOrder": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Advanced Java"))
                .andExpect(jsonPath("$.courseId").value(10));

        verify(sectionService).updateSection(
                eq(1L),
                any(UpdateSectionRequest.class),
                eq(instructorEmail)
        );
    }

    // 5. Delete section successfully

    @Test
    void instructorCanDeleteSection() throws Exception {

        doNothing().when(sectionService)
                .deleteSection(1L, instructorEmail);

        mockMvc.perform(delete("/api/sections/1"))
                .andExpect(status().isNoContent());

        verify(sectionService).deleteSection(
                1L,
                instructorEmail
        );
    }

    // 6. Create multiple sections successfully

    @Test
    void instructorCanCreateMultipleSections() throws Exception {

        SectionResponse secondSection = new SectionResponse(
                2L,
                "OOP",
                "Object oriented programming",
                2,
                10L,
                LocalDateTime.of(2026, 1, 2, 10, 0)
        );

        when(sectionService.createMultipleSections(
                anyList(),
                eq(instructorEmail)
        )).thenReturn(List.of(sampleSection, secondSection));

        mockMvc.perform(post("/api/sections/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [
                                    {
                                        "title": "Java Basics",
                                        "description": "Introduction to Java",
                                        "sectionOrder": 1,
                                        "courseId": 10
                                    },
                                    {
                                        "title": "OOP",
                                        "description": "Object oriented programming",
                                        "sectionOrder": 2,
                                        "courseId": 10
                                    }
                                ]
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Java Basics"))
                .andExpect(jsonPath("$[1].title").value("OOP"));

        verify(sectionService).createMultipleSections(
                anyList(),
                eq(instructorEmail)
        );
    }

    // 7. Reject invalid section request

    @Test
    void createSectionRejectsInvalidRequest() throws Exception {

        mockMvc.perform(post("/api/sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "description": "Invalid section",
                                    "sectionOrder": 0,
                                    "courseId": -10
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(sectionService);
    }

    // 8. Reject section request with missing required fields

    @Test
    void createSectionRejectsMissingFields() throws Exception {

        mockMvc.perform(post("/api/sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Java Basics"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sectionService);
    }

    // 9. Reject update with invalid section order

    @Test
    void updateSectionRejectsInvalidOrder() throws Exception {

        mockMvc.perform(put("/api/sections/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Advanced Java",
                                    "description": "Advanced concepts",
                                    "sectionOrder": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sectionService);
    }
}
