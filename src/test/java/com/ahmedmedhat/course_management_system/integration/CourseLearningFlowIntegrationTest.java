
package com.ahmedmedhat.course_management_system.integration;

import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.LessonRepository;
import com.ahmedmedhat.course_management_system.repository.SectionRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:course_flow_test;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "jwt.expiration=3600000"
})
@AutoConfigureMockMvc
class CourseLearningFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User instructor;

    @BeforeEach
    void setUp() {
        lessonRepository.deleteAll();
        sectionRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();

        instructor = userRepository.saveAndFlush(new User(
                "Test",
                "Instructor",
                "instructor@test.com",
                passwordEncoder.encode("Password123!"),
                Role.INSTRUCTOR
        ));
    }

    @Test
    @WithMockUser(
            username = "instructor@test.com",
            roles = "INSTRUCTOR"
    )
    void instructorCanCreateCourseSectionAndLessonAndRetrieveLesson()
            throws Exception {

        // 1. Create a course through the REST API.

        String courseResponse = mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Spring Boot Testing",
                                  "description": "Integration testing course",
                                  "price": 150.00,
                                  "instructorId": %d
                                }
                                """.formatted(instructor.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Spring Boot Testing"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long courseId = objectMapper.readTree(courseResponse)
                .get("id").asLong();


        // 2. Create a section inside the course.

        String sectionResponse = mockMvc.perform(post("/api/sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Getting Started",
                                  "description": "First section",
                                  "sectionOrder": 1,
                                  "courseId": %d
                                }
                                """.formatted(courseId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Getting Started"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long sectionId = objectMapper.readTree(sectionResponse)
                .get("id").asLong();


        // 3. Create a lesson inside the section.

        String lessonResponse = mockMvc.perform(post("/api/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "What is Spring Boot?",
                                  "content": "Introduction lesson",
                                  "videoUrl": "https://example.com/spring",
                                  "durationMinutes": 12,
                                  "lessonOrder": 1,
                                  "sectionId": %d
                                }
                                """.formatted(sectionId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("What is Spring Boot?"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long lessonId = objectMapper.readTree(lessonResponse)
                .get("id").asLong();


        // 4. Retrieve the lesson through the REST API.

        mockMvc.perform(get("/api/lessons/{id}", lessonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("What is Spring Boot?"))
                .andExpect(jsonPath("$.sectionId")
                        .value(sectionId));


        // 5. Verify that all records were actually persisted.

        assertEquals(1, courseRepository.count());
        assertEquals(1, sectionRepository.count());
        assertEquals(1, lessonRepository.count());
    }
}
