
package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.EnrollmentResponse;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Enrollment;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.EnrolmentRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrolmentRepository enrolmentRepository;

    @Mock
    private CourseServiceImpl courseServiceImpl;

    @Mock
    private CourseAuthorizationService courseAuthorizationService;

    @InjectMocks
    private EnrollmentServiceImpl enrollmentService;

    private User student;
    private User instructor;
    private User anotherStudent;
    private Course course;

    @BeforeEach
    void setUp() {

        student = new User(
                "Ahmed",
                "Medhat",
                "student@test.com",
                "encodedPassword",
                Role.STUDENT
        );
        student.setId(1L);

        anotherStudent = new User(
                "Mohamed",
                "Ali",
                "another@test.com",
                "encodedPassword",
                Role.STUDENT
        );
        anotherStudent.setId(3L);

        instructor = new User(
                "Test",
                "Instructor",
                "instructor@test.com",
                "encodedPassword",
                Role.INSTRUCTOR
        );
        instructor.setId(2L);

        course = new Course(
                "Java Programming",
                "Complete Java course",
                new BigDecimal("500.00"),
                instructor,
                null,
                null
        );
        course.setId(10L);
    }

    // 1. Student successfully enrolls in a course

    @Test
    void createEnrollmentSuccessfully() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository
                .existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(false);

        when(enrolmentRepository.save(any(Enrollment.class)))
                .thenAnswer(invocation -> {
                    Enrollment enrollment = invocation.getArgument(0);
                    enrollment.setId(100L);
                    enrollment.setEnrolledAt(LocalDateTime.now());
                    return enrollment;
                });

        EnrollmentResponse response =
                enrollmentService.createEnrollment(
                        "student@test.com",
                        10L
                );

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals(1L, response.studentId());
        assertEquals(10L, response.courseId());

        assertEquals("Java Programming", response.course().title());
        assertEquals(new BigDecimal("500.00"), response.course().price());
        assertEquals("Test Instructor",
                response.course().instructorName());

        assertNotNull(response.createdAt());

        verify(enrolmentRepository).save(any(Enrollment.class));
    }

    // 2. Duplicate enrollment is rejected

    @Test
    void createEnrollmentThrowsExceptionWhenAlreadyEnrolled() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository
                .existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(true);

        assertThrows(
                DuplicateResource.class,
                () -> enrollmentService.createEnrollment(
                        "student@test.com",
                        10L
                )
        );

        verify(enrolmentRepository, never())
                .save(any(Enrollment.class));
    }

    // 3. Enrollment in a nonexistent course is rejected

    @Test
    void createEnrollmentThrowsExceptionWhenCourseNotFound() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> enrollmentService.createEnrollment(
                        "student@test.com",
                        99L
                )
        );

        verify(enrolmentRepository, never())
                .save(any(Enrollment.class));
    }

    // 4. Non-students cannot enroll

    @Test
    void createEnrollmentRejectsNonStudentUsers() {

        when(userRepository.findByEmail("instructor@test.com"))
                .thenReturn(Optional.of(instructor));

        assertThrows(
                BadRequestException.class,
                () -> enrollmentService.createEnrollment(
                        "instructor@test.com",
                        10L
                )
        );

        verify(courseRepository, never()).findById(anyLong());

        verify(enrolmentRepository, never())
                .save(any(Enrollment.class));
    }

    // 5. Student retrieves their enrollments

    @Test
    void getEnrollmentsByStudentEmailSuccessfully() {

        Enrollment enrollment = new Enrollment();
        enrollment.setId(100L);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledAt(LocalDateTime.now());

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(enrolmentRepository.findByStudentId(1L))
                .thenReturn(List.of(enrollment));

        List<EnrollmentResponse> responses =
                enrollmentService.getEnrollmentsByStudentEmail(
                        "student@test.com"
                );

        assertNotNull(responses);
        assertEquals(1, responses.size());

        assertEquals(100L, responses.get(0).id());
        assertEquals(1L, responses.get(0).studentId());
        assertEquals(10L, responses.get(0).courseId());

        verify(enrolmentRepository).findByStudentId(1L);
    }

    // 6. Instructor retrieves enrollments for their course

    @Test
    void getEnrollmentsByCourseIdSuccessfully() {

        Enrollment enrollment = new Enrollment();
        enrollment.setId(100L);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrolledAt(LocalDateTime.now());

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(userRepository.findByEmail("instructor@test.com"))
                .thenReturn(Optional.of(instructor));

        when(enrolmentRepository.findByCourseId(10L))
                .thenReturn(List.of(enrollment));

        List<EnrollmentResponse> responses =
                enrollmentService.getEnrollmentsByCourseId(
                        10L,
                        "instructor@test.com"
                );

        assertEquals(1, responses.size());
        assertEquals(100L, responses.get(0).id());
        assertEquals(1L, responses.get(0).studentId());

        verify(courseAuthorizationService)
                .verifyCourseOwnershipOrAdmin(course, instructor);

        verify(enrolmentRepository).findByCourseId(10L);
    }

    // 7. Instructor cannot retrieve enrollments for another instructor's course

    @Test
    void getEnrollmentsByCourseIdRejectsUnauthorizedInstructor() {

        User anotherInstructor = new User(
                "Other",
                "Instructor",
                "other@test.com",
                "encodedPassword",
                Role.INSTRUCTOR
        );
        anotherInstructor.setId(4L);

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(userRepository.findByEmail("other@test.com"))
                .thenReturn(Optional.of(anotherInstructor));

        doThrow(new AccessDeniedException(
                "Instructors can only modify their own courses"))
                .when(courseAuthorizationService)
                .verifyCourseOwnershipOrAdmin(course, anotherInstructor);

        assertThrows(
                AccessDeniedException.class,
                () -> enrollmentService.getEnrollmentsByCourseId(
                        10L,
                        "other@test.com"
                )
        );

        verify(enrolmentRepository, never()).findByCourseId(anyLong());
    }

    // 8. Student successfully unenrolls from a course

    @Test
    void deleteEnrollmentSuccessfully() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository
                .existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> enrollmentService.deleteEnrollment(
                        "student@test.com",
                        10L
                )
        );

        verify(enrolmentRepository)
                .deleteByStudentIdAndCourseId(1L, 10L);
    }

    // 9. Student cannot unenroll if no enrollment exists

    @Test
    void deleteEnrollmentThrowsExceptionWhenNotEnrolled() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository
                .existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> enrollmentService.deleteEnrollment(
                        "student@test.com",
                        10L
                )
        );

        verify(enrolmentRepository, never())
                .deleteByStudentIdAndCourseId(anyLong(), anyLong());
    }

    // 10. Student cannot unenroll from a nonexistent course

    @Test
    void deleteEnrollmentThrowsExceptionWhenCourseNotFound() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> enrollmentService.deleteEnrollment(
                        "student@test.com",
                        99L
                )
        );

        verify(enrolmentRepository, never())
                .deleteByStudentIdAndCourseId(anyLong(), anyLong());
    }

    // 11. Non-student users cannot unenroll

    @Test
    void deleteEnrollmentRejectsNonStudentUsers() {

        when(userRepository.findByEmail("instructor@test.com"))
                .thenReturn(Optional.of(instructor));

        assertThrows(
                DuplicateResource.class,
                () -> enrollmentService.deleteEnrollment(
                        "instructor@test.com",
                        10L
                )
        );

        verify(courseRepository, never()).findById(anyLong());

        verify(enrolmentRepository, never())
                .deleteByStudentIdAndCourseId(anyLong(), anyLong());
    }
}
