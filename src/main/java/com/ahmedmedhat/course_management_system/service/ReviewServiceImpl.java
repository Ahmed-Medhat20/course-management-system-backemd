package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.ReviewRequest;
import com.ahmedmedhat.course_management_system.dto.ReviewResponse;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Review;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.EnrolmentRepository;
import com.ahmedmedhat.course_management_system.repository.ReviewRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final EnrolmentRepository enrolmentRepository;

    public ReviewServiceImpl(UserRepository userRepository,
                             ReviewRepository reviewRepository,
                             CourseRepository courseRepository,
                             EnrolmentRepository enrolmentRepository) {
        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
        this.courseRepository = courseRepository;
        this.enrolmentRepository = enrolmentRepository;
    }

    @Override
    @Transactional
    public ReviewResponse submitReview(Long id, ReviewRequest reviewRequest,
                                       String currentUserEmail) {

        User student = userRepository.findByEmail(currentUserEmail).
                orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Course course = courseRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));

        verifyStudentEnrollment(student, course);

        if (reviewRepository.findByStudentIdAndCourseId(student.getId(), course.getId()).isPresent()) {

            throw new DuplicateResource("Students can only review a course once");
        }

        Review review = new Review();
        review.setRating(reviewRequest.rating());
        review.setComment(reviewRequest.comment());
        review.setCourse(course);
        review.setStudent(student);

        Review savedReview = reviewRepository.save(review);

        return mapToReviewResponse(savedReview);
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(Long id, ReviewRequest reviewRequest, String currentUserEmail) {

        User student = userRepository.findByEmail(currentUserEmail).
                orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Review review = reviewRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + id));

        Course course = courseRepository.findById(review.getCourse().getId()).
                orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        verifyStudentEnrollment(student, course);
        verifyReviewOwnership(review, student);

        review.setRating(reviewRequest.rating());
        review.setComment(reviewRequest.comment());
        review.setCourse(course);
        review.setStudent(student);

        Review updatedReview = reviewRepository.save(review);

        return mapToReviewResponse(updatedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse findById(Long id) {

        Review review = reviewRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Review not found with ID: " + id));

        return mapToReviewResponse(review);
    }
    @Transactional(readOnly = true)
    @Override

    public List<ReviewResponse> findByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {

            throw new ResourceNotFoundException("Course not found with ID: " + courseId);

        }

        return reviewRepository
                .findByCourseId(courseId)
                .stream()
                .map(this::mapToReviewResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> findByStudentId(Long studentId) {

        if (!userRepository.existsById(studentId)) {

            throw new ResourceNotFoundException("Student not found with ID: " + studentId);
        }
        return reviewRepository
                .findByStudentId(studentId)
                .stream()
                .map(this::mapToReviewResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteReview(Long id, String currentUserEmail) {

        User student = userRepository.findByEmail(currentUserEmail).
                orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Review review = reviewRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + id));

        Course course = courseRepository.findById(review.getCourse().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + id));

        verifyStudentEnrollment(student, course);
        verifyReviewOwnership(review, student);

        reviewRepository.delete(review);
    }


    ReviewResponse mapToReviewResponse(Review review) {

        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getStudent().getId(),
                review.getCourse().getId(),
                review.getCreatedAt()
        );
    }

    void verifyStudentEnrollment(User user, Course course) {

        boolean isStudent = user.getRole() == Role.STUDENT;
        boolean isEnrolled = enrolmentRepository.existsByStudentIdAndCourseId(user.getId(), course.getId());

        if (!isStudent) {

            throw new BadRequestException("Students only are allowed to review a course");
        }

        if (!isEnrolled) {
            throw new BadRequestException("Student must be enrolled to review a course");
        }
    }

    private void verifyReviewOwnership(
            Review review,
            User student) {

        if (!review.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException(
                    "Students are only allowed to modify their own reviews");
        }
    }
}
