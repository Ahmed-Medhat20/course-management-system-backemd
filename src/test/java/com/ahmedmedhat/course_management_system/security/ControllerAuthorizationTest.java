
package com.ahmedmedhat.course_management_system.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:authorization_test;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "jwt.expiration=3600000"
})
@AutoConfigureMockMvc
class ControllerAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String COURSE_JSON = """
            {
              "title": "Spring Boot",
              "description": "Spring Boot course",
              "price": 100.00,
              "instructorId": 1
            }
            """;

    private static final String SECTION_JSON = """
            {
              "title": "Introduction",
              "description": "Introduction section",
              "sectionOrder": 1,
              "courseId": 1
            }
            """;

    private static final String LESSON_JSON = """
            {
              "title": "First lesson",
              "content": "Lesson content",
              "videoUrl": "https://example.com/video",
              "durationMinutes": 10,
              "lessonOrder": 1,
              "sectionId": 1
            }
            """;

    @Test
    void unauthenticatedUserCannotAccessCourses() throws Exception {
        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateCourse() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(COURSE_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateSection() throws Exception {
        mockMvc.perform(post("/api/sections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SECTION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateLesson() throws Exception {
        mockMvc.perform(post("/api/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LESSON_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateSectionsInBulk() throws Exception {
        mockMvc.perform(post("/api/sections/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + SECTION_JSON + "]"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateLessonsInBulk() throws Exception {
        mockMvc.perform(post("/api/lessons/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + LESSON_JSON + "]"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "instructor@test.com", roles = "INSTRUCTOR")
    void instructorCannotCreateCoursesInBulk() throws Exception {
        mockMvc.perform(post("/api/courses/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + COURSE_JSON + "]"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "instructor@test.com", roles = "INSTRUCTOR")
    void instructorCannotEnrollStudents() throws Exception {
        mockMvc.perform(post("/api/enrollments")
                        .param("courseId", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void adminCannotUseStudentOnlyProgressEndpoint() throws Exception {
        mockMvc.perform(get("/api/progress/courses/1"))
                .andExpect(status().isForbidden());
    }
}
