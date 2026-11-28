package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.ReviewRequest;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Review;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.EnrolmentRepository;
import com.ahmedmedhat.course_management_system.repository.ReviewRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {
    @Mock UserRepository userRepository;
    @Mock ReviewRepository reviewRepository;
    @Mock CourseRepository courseRepository;
    @Mock EnrolmentRepository enrolmentRepository;
    @InjectMocks ReviewServiceImpl service;

    private User student;
    private User anotherStudent;
    private Course course;
    private Review review;

    @BeforeEach
    void setUp() {
        student = new User("Student", "One", "student@test.com", "encoded", Role.STUDENT);
        student.setId(1L);
        anotherStudent = new User("Student", "Two", "other@test.com", "encoded", Role.STUDENT);
        anotherStudent.setId(2L);
        User instructor = new User("Course", "Owner", "owner@test.com", "encoded", Role.INSTRUCTOR);
        instructor.setId(3L);
        course = new Course("Java", "Course", BigDecimal.TEN, instructor, null, null);
        course.setId(10L);
        review = new Review();
        review.setId(20L);
        review.setRating(4);
        review.setComment("Good course");
        review.setStudent(student);
        review.setCourse(course);
    }

    @Test
    void submitReviewSavesReviewWhenStudentIsEnrolledAndHasNotReviewed() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(true);
        when(reviewRepository.findByStudentIdAndCourseId(1L, 10L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review saved = invocation.getArgument(0);
            saved.setId(20L);
            return saved;
        });

        var response = service.submitReview(10L, new ReviewRequest(5, "Excellent"), "student@test.com");

        assertEquals(5, response.rating());
        assertEquals("Excellent", response.comment());
        assertEquals(1L, response.studentId());
        assertEquals(10L, response.courseId());
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void submitReviewRejectsStudentWhoIsNotEnrolled() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> service.submitReview(
                10L, new ReviewRequest(5, "Excellent"), "student@test.com"));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void submitReviewRejectsSecondReviewForSameCourse() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(true);
        when(reviewRepository.findByStudentIdAndCourseId(1L, 10L)).thenReturn(Optional.of(review));

        assertThrows(DuplicateResource.class, () -> service.submitReview(
                10L, new ReviewRequest(5, "Again"), "student@test.com"));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void updateReviewRejectsChangingAnotherStudentsReview() {
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(anotherStudent));
        when(reviewRepository.findById(20L)).thenReturn(Optional.of(review));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrolmentRepository.existsByStudentIdAndCourseId(2L, 10L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> service.updateReview(
                20L, new ReviewRequest(1, "Changed"), "other@test.com"));
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void deleteReviewDeletesReviewOwnedByEnrolledStudent() {
        when(userRepository.findByEmail("student@test.com")).thenReturn(Optional.of(student));
        when(reviewRepository.findById(20L)).thenReturn(Optional.of(review));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(true);

        assertDoesNotThrow(() -> service.deleteReview(20L, "student@test.com"));
        verify(reviewRepository).delete(review);
    }
}
