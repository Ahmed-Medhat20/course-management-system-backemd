
package com.ahmedmedhat.course_management_system.integration;

import com.ahmedmedhat.course_management_system.entity.*;
import com.ahmedmedhat.course_management_system.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:student_flow_db;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=012345678901234567890123456789012345678901234567",
        "jwt.expiration=86400000"
})
@AutoConfigureMockMvc
class StudentLearningFlowIntegrationTest {

    private static final String STUDENT_EMAIL = "student@test.com";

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
    private EnrolmentRepository enrolmentRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    private Course course;
    private Lesson lesson;

    @BeforeEach
    void setUp() {

        reviewRepository.deleteAll();
        lessonProgressRepository.deleteAll();
        enrolmentRepository.deleteAll();
        lessonRepository.deleteAll();
        sectionRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();

        User instructor = userRepository.save(
                new User(
                        "Test",
                        "Instructor",
                        "instructor@test.com",
                        "password",
                        Role.INSTRUCTOR
                )
        );

        userRepository.save(
                new User(
                        "Test",
                        "Student",
                        STUDENT_EMAIL,
                        "password",
                        Role.STUDENT
                )
        );

        course = courseRepository.save(
                new Course(
                        "Spring Boot Testing",
                        "Learn integration testing",
                        new BigDecimal("99.99"),
                        instructor,
                        null,
                        null
                )
        );

        Section section = new Section();
        section.setTitle("Introduction");
        section.setDescription("Introduction section");
        section.setSectionOrder(1);
        section.setCourse(course);

        section = sectionRepository.save(section);

        lesson = new Lesson();
        lesson.setTitle("First Lesson");
        lesson.setContent("Introduction to Spring Boot");
        lesson.setUrl("https://example.com/video");
        lesson.setDurationMinutes(15);
        lesson.setLessonOrder(1);
        lesson.setSection(section);

        lesson = lessonRepository.save(lesson);
    }

    @Test
    @WithMockUser(username = STUDENT_EMAIL, roles = "STUDENT")
    void studentCanEnrollCompleteLessonCheckProgressAndSubmitReview()
            throws Exception {

        // 1. Student enrolls in the course.
        mockMvc.perform(
                        post("/api/enrollments")
                                .param("courseId", course.getId().toString())
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseId")
                        .value(course.getId()));

        // 2. Student can see their enrollment.
        mockMvc.perform(
                        get("/api/enrollments/my-enrollments")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // 3. Student completes the lesson.
        mockMvc.perform(
                        post("/api/progress/lessons/"
                                + lesson.getId() + "/complete")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonId")
                        .value(lesson.getId()))
                .andExpect(jsonPath("$.completed")
                        .value(true));

        // 4. Student checks course progress.
        mockMvc.perform(
                        get("/api/progress/courses/" + course.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId")
                        .value(course.getId()))
                .andExpect(jsonPath("$.totalLessons").value(1))
                .andExpect(jsonPath("$.completedLessons").value(1))
                .andExpect(jsonPath("$.progressPercentage").value(100.0));

        // 5. Student submits a review.
        mockMvc.perform(
                        post("/api/reviews/courses/" + course.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "rating": 5,
                                            "comment": "Excellent course!"
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment")
                        .value("Excellent course!"))
                .andExpect(jsonPath("$.courseId")
                        .value(course.getId()));

        // 6. Student can retrieve course reviews.
        mockMvc.perform(
                        get("/api/reviews/courses/" + course.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].rating").value(5));

        // 7. Verify that all operations persisted in the database.
        org.junit.jupiter.api.Assertions.assertEquals(
                1, enrolmentRepository.count());

        org.junit.jupiter.api.Assertions.assertEquals(
                1, lessonProgressRepository.count());

        org.junit.jupiter.api.Assertions.assertEquals(
                1, reviewRepository.count());
    }
}
