
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.service.CourseService;
import com.ahmedmedhat.course_management_system.service.EnrollmentService;
import com.ahmedmedhat.course_management_system.service.LessonService;
import com.ahmedmedhat.course_management_system.service.SectionService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.security.test.context.support.WithMockUser;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private SectionService sectionService;

    @MockitoBean
    private LessonService lessonService;

    @MockitoBean
    private EnrollmentService enrollmentService;

    // 1. Unauthenticated users cannot access protected endpoints

    @Test
    void unauthenticatedUserCannotAccessCourses() throws Exception {

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isUnauthorized());
    }

    // 2. Students cannot create courses

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateCourse() throws Exception {

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Java Programming",
                                "description": "Java course",
                                "price": 500.00,
                                "instructorId": 2
                            }
                            """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    // 3. Students cannot create sections in bulk

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateMultipleSections() throws Exception {

        mockMvc.perform(post("/api/sections/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(sectionService);
    }

    // 4. Students cannot create lessons in bulk

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotCreateMultipleLessons() throws Exception {

        mockMvc.perform(post("/api/lessons/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(lessonService);
    }

    // 5. Instructors cannot use the admin-only bulk course endpoint

    @Test
    @WithMockUser(username = "instructor@test.com", roles = "INSTRUCTOR")
    void instructorCannotCreateCoursesInBulk() throws Exception {

        mockMvc.perform(post("/api/courses/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    // 6. Students cannot view course enrollments

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotViewCourseEnrollments() throws Exception {

        mockMvc.perform(get("/api/enrollments/courses/10"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(enrollmentService);
    }

    // 7. Instructors cannot access student-only enrollment endpoint

    @Test
    @WithMockUser(username = "instructor@test.com", roles = "INSTRUCTOR")
    void instructorCannotAccessMyEnrollmentsEndpoint() throws Exception {

        mockMvc.perform(get("/api/enrollments/my-enrollments"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(enrollmentService);
    }

    // 8. Students cannot delete courses

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotDeleteCourse() throws Exception {

        mockMvc.perform(delete("/api/courses/10"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(courseService);
    }

    // 9. Students cannot update lessons

    @Test
    @WithMockUser(username = "student@test.com", roles = "STUDENT")
    void studentCannotUpdateLesson() throws Exception {

        mockMvc.perform(put("/api/lessons/30")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Java Variables",
                                "content": "Introduction to variables",
                                "videoUrl": "https://example.com/video",
                                "durationMinutes": 15,
                                "lessonOrder": 1
                            }
                            """))
                .andExpect(status().isForbidden());

        verifyNoInteractions(lessonService);
    }
}
