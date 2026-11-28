
package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.*;

class CourseAuthorizationServiceTest {

    private CourseAuthorizationService authorizationService;

    private User instructor;
    private User anotherInstructor;
    private User admin;
    private User student;
    private Course course;

    @BeforeEach
    void setUp() {

        authorizationService = new CourseAuthorizationService();

        instructor = new User(
                "Ahmed", "Instructor",
                "instructor@test.com", "encoded",
                Role.INSTRUCTOR
        );
        instructor.setId(1L);

        anotherInstructor = new User(
                "Other", "Instructor",
                "other@test.com", "encoded",
                Role.INSTRUCTOR
        );
        anotherInstructor.setId(2L);

        admin = new User(
                "Admin", "User",
                "admin@test.com", "encoded",
                Role.ADMIN
        );
        admin.setId(3L);

        student = new User(
                "Student", "User",
                "student@test.com", "encoded",
                Role.STUDENT
        );
        student.setId(4L);

        course = new Course(
                "Java Programming",
                "Java course",
                null,
                instructor,
                null,
                null
        );
        course.setId(10L);
    }

    @Test
    void instructorCanAccessOwnCourse() {

        assertDoesNotThrow(() ->
                authorizationService.verifyCourseOwnershipOrAdmin(
                        course, instructor
                )
        );
    }

    @Test
    void instructorCannotAccessAnotherInstructorsCourse() {

        assertThrows(
                AccessDeniedException.class,
                () -> authorizationService.verifyCourseOwnershipOrAdmin(
                        course, anotherInstructor
                )
        );
    }

    @Test
    void adminCanAccessAnyCourse() {

        assertDoesNotThrow(() ->
                authorizationService.verifyCourseOwnershipOrAdmin(
                        course, admin
                )
        );
    }

    @Test
    void studentCannotAccessInstructorCourseManagement() {

        assertThrows(
                AccessDeniedException.class,
                () -> authorizationService.verifyCourseOwnershipOrAdmin(
                        course, student
                )
        );
    }

    @Test
    void nullCourseIsRejected() {

        assertThrows(
                RuntimeException.class,
                () -> authorizationService.verifyCourseOwnershipOrAdmin(
                        null, instructor
                )
        );
    }

    @Test
    void nullUserIsRejected() {

        assertThrows(
                RuntimeException.class,
                () -> authorizationService.verifyCourseOwnershipOrAdmin(
                        course, null
                )
        );
    }
}
