
package com.ahmedmedhat.course_management_system.integration;

import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Enrollment;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.EnrolmentRepository;
import com.ahmedmedhat.course_management_system.repository.ReviewRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reviewdb;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=0123456789012345678901234567890123456789012345678901234567890123",
        "jwt.expiration=86400000"
})
@AutoConfigureMockMvc
class ReviewIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrolmentRepository enrolmentRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    private User student;
    private Course course;

    @BeforeEach
    void setUp() {

        reviewRepository.deleteAll();
        enrolmentRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();

        User instructor = userRepository.save(
                new User(
                        "Test",
                        "Instructor",
                        "review-instructor@test.com",
                        "Password123!",
                        Role.INSTRUCTOR
                )
        );

        student = userRepository.save(
                new User(
                        "Test",
                        "Student",
                        "review-student@test.com",
                        "Password123!",
                        Role.STUDENT
                )
        );

        course = courseRepository.save(
                new Course(
                        "Spring Boot Course",
                        "Integration testing course",
                        new BigDecimal("500.00"),
                        instructor,
                        null,
                        null
                )
        );

        // The student must be enrolled before submitting a review.
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);

        enrolmentRepository.save(enrollment);
    }

    @Test
    @WithMockUser(
            username = "review-student@test.com",
            roles = "STUDENT"
    )
    void studentCanCreateUpdateRetrieveAndDeleteReview()
            throws Exception {

        // 1. Create a review.
        String response = mockMvc.perform(
                        post("/api/reviews/courses/{courseId}", course.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "rating": 5,
                                            "comment": "Excellent course"
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment")
                        .value("Excellent course"))
                .andExpect(jsonPath("$.studentId")
                        .value(student.getId()))
                .andExpect(jsonPath("$.courseId")
                        .value(course.getId()))
                .andExpect(jsonPath("$.reviewedAt").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract the created review ID.
        com.fasterxml.jackson.databind.JsonNode json =
                new com.fasterxml.jackson.databind.ObjectMapper()
                        .readTree(response);

        long reviewId = json.get("id").asLong();

        // 2. Update the review.
        mockMvc.perform(
                        put("/api/reviews/{reviewId}", reviewId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "rating": 4,
                                            "comment": "Very good course"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(4))
                .andExpect(jsonPath("$.comment")
                        .value("Very good course"));

        // 3. Retrieve the review by ID.
        mockMvc.perform(
                        get("/api/reviews/{reviewId}", reviewId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reviewId))
                .andExpect(jsonPath("$.rating").value(4));

        // 4. Retrieve reviews for the course.
        mockMvc.perform(
                        get("/api/reviews/courses/{courseId}", course.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].rating").value(4));

        // 5. Delete the review.
        mockMvc.perform(
                        delete("/api/reviews/{reviewId}", reviewId)
                )
                .andExpect(status().isNoContent());

        // 6. Verify database state.
        assertEquals(0, reviewRepository.count());
    }

    @Test
    @WithMockUser(
            username = "review-student@test.com",
            roles = "STUDENT"
    )
    void studentCannotSubmitDuplicateReview() throws Exception {

        // First review.
        mockMvc.perform(
                        post("/api/reviews/courses/{courseId}", course.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "rating": 5,
                                            "comment": "Excellent"
                                        }
                                        """)
                )
                .andExpect(status().isCreated());

        // Second review for the same course should fail.
        mockMvc.perform(
                        post("/api/reviews/courses/{courseId}", course.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "rating": 4,
                                            "comment": "Another review"
                                        }
                                        """)
                )
                .andExpect(status().isConflict());

        assertEquals(1, reviewRepository.count());
    }

    @Test
    @WithMockUser(
            username = "review-student@test.com",
            roles = "STUDENT"
    )
    void studentCannotReviewWithoutEnrollment() throws Exception {

        enrolmentRepository.deleteAll();

        mockMvc.perform(
                        post("/api/reviews/courses/{courseId}", course.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "rating": 5,
                                            "comment": "Excellent course"
                                        }
                                        """)
                )
                .andExpect(status().isBadRequest());

        assertEquals(0, reviewRepository.count());
    }
}
