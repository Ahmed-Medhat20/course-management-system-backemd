package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.CourseProgressResponse;
import com.ahmedmedhat.course_management_system.dto.LessonProgressResponse;
import com.ahmedmedhat.course_management_system.entity.*;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LessonProgressServiceImpl implements LessonProgressService{

   private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final EnrolmentRepository enrolmentRepository;

    public LessonProgressServiceImpl(
            UserRepository userRepository,
            CourseRepository courseRepository,
            LessonRepository lessonRepository,
            LessonProgressRepository lessonProgressRepository,
            EnrolmentRepository enrolmentRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.enrolmentRepository = enrolmentRepository;
    }

    @Override
    @Transactional
    public LessonProgressResponse markLessonCompleted(String currentUserEmail, Long lessonId)
    {
        User student = userRepository.findByEmail(currentUserEmail).
                orElseThrow(()-> new ResourceNotFoundException("User not found"));

        Lesson lesson = lessonRepository.findById(lessonId).orElseThrow(()->
                new ResourceNotFoundException("Lesson not found with ID: " + lessonId));

        verifyStudentEnrollment(student,lesson.getSection().getCourse());

        LessonProgress lessonProgress = lessonProgressRepository.findByUser_IdAndLesson_Id(
                student.getId(),lessonId
        ) .orElseGet(() -> {
            LessonProgress newProgress =
                    new LessonProgress();

            newProgress.setUser(student);
            newProgress.setLesson(lesson);

            return newProgress;
        });

        if (!lessonProgress.isCompleted()) {
            lessonProgress.setCompleted(true);
            lessonProgress.setCompletedAt(LocalDateTime.now());
        }

        LessonProgress savedLessonProgress = lessonProgressRepository.save(lessonProgress);

        return new LessonProgressResponse(
                savedLessonProgress.getLesson().getId(),
                savedLessonProgress.isCompleted(),
                savedLessonProgress.getCompletedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CourseProgressResponse getCourseProgress(String currentUserEmail, Long courseId) {

        User student = userRepository.findByEmail(currentUserEmail).
                orElseThrow(()-> new ResourceNotFoundException("User not found"));

        Course course = courseRepository.findById(courseId).orElseThrow(()->
                new ResourceNotFoundException("Course not found with ID: " + courseId));

        verifyStudentEnrollment(student,course);

        long totalLessons =
                lessonRepository.countBySection_Course_Id(courseId);

        long completedLessons =
                lessonProgressRepository
                        .countByUser_IdAndLesson_Section_Course_IdAndCompletedTrue(
                                student.getId(),
                                courseId
                        );

        double percentage = totalLessons == 0
                ? 0.0
                : (completedLessons * 100.0) / totalLessons;

        return new CourseProgressResponse(
                courseId,
                totalLessons,
                completedLessons,
                Math.round(percentage * 100.0) / 100.0);

    }

    void verifyStudentEnrollment(User user, Course course) {

        boolean isStudent = user.getRole() == Role.STUDENT;
        boolean isEnrolled = enrolmentRepository.existsByStudentIdAndCourseId(user.getId(), course.getId());

        if (!isStudent) {

            throw new BadRequestException("Students only are allowed to modify lessons progress");
        }

        if (!isEnrolled) {
            throw new BadRequestException("Student is not enrolled in the course related to this lesson");
        }
    }
}
