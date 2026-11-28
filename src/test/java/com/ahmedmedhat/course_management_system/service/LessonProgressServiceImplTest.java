
package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.CourseProgressResponse;
import com.ahmedmedhat.course_management_system.dto.LessonProgressResponse;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Lesson;
import com.ahmedmedhat.course_management_system.entity.LessonProgress;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.Section;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.EnrolmentRepository;
import com.ahmedmedhat.course_management_system.repository.LessonProgressRepository;
import com.ahmedmedhat.course_management_system.repository.LessonRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonProgressServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private LessonProgressRepository lessonProgressRepository;

    @Mock
    private EnrolmentRepository enrolmentRepository;

    @InjectMocks
    private LessonProgressServiceImpl service;

    private User student;
    private User instructor;
    private Course course;
    private Section section;
    private Lesson lesson;

    @BeforeEach
    void setUp() {

        student = new User(
                "Test",
                "Student",
                "student@test.com",
                "encoded",
                Role.STUDENT
        );
        student.setId(1L);

        instructor = new User(
                "Test",
                "Instructor",
                "instructor@test.com",
                "encoded",
                Role.INSTRUCTOR
        );
        instructor.setId(2L);

        course = new Course(
                "Java Programming",
                "Java course",
                BigDecimal.TEN,
                instructor,
                null,
                null
        );
        course.setId(10L);

        section = new Section();
        section.setId(20L);
        section.setTitle("Introduction");
        section.setCourse(course);

        lesson = new Lesson();
        lesson.setId(30L);
        lesson.setTitle("Variables");
        lesson.setSection(section);
    }

    @Test
    void markLessonCompletedSuccessfully() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(lessonRepository.findById(30L))
                .thenReturn(Optional.of(lesson));

        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(true);

        when(lessonProgressRepository.findByUser_IdAndLesson_Id(1L, 30L))
                .thenReturn(Optional.empty());

        when(lessonProgressRepository.save(any(LessonProgress.class)))
                .thenAnswer(invocation -> {
                    LessonProgress progress = invocation.getArgument(0);
                    progress.setId(100L);
                    return progress;
                });

        LessonProgressResponse response =
                service.markLessonCompleted("student@test.com", 30L);

        assertEquals(30L, response.lessonId());
        assertTrue(response.completed());
        assertNotNull(response.completedAt());

        verify(lessonProgressRepository).save(any(LessonProgress.class));
    }

    @Test
    void markLessonCompletedDoesNotDuplicateExistingProgress() {

        LocalDateTime originalCompletionTime =
                LocalDateTime.of(2026, 10, 1, 12, 0);

        LessonProgress existingProgress = new LessonProgress();
        existingProgress.setId(100L);
        existingProgress.setUser(student);
        existingProgress.setLesson(lesson);
        existingProgress.setCompleted(true);
        existingProgress.setCompletedAt(originalCompletionTime);

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(lessonRepository.findById(30L))
                .thenReturn(Optional.of(lesson));

        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(true);

        when(lessonProgressRepository.findByUser_IdAndLesson_Id(1L, 30L))
                .thenReturn(Optional.of(existingProgress));

        when(lessonProgressRepository.save(existingProgress))
                .thenReturn(existingProgress);

        LessonProgressResponse response =
                service.markLessonCompleted("student@test.com", 30L);

        assertEquals(30L, response.lessonId());
        assertTrue(response.completed());

        assertEquals(
                originalCompletionTime,
                response.completedAt()
        );

        verify(lessonProgressRepository, times(1))
                .save(existingProgress);
    }

    @Test
    void markLessonCompletedRejectsStudentWhoIsNotEnrolled() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(lessonRepository.findById(30L))
                .thenReturn(Optional.of(lesson));

        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(false);

        assertThrows(
                BadRequestException.class,
                () -> service.markLessonCompleted(
                        "student@test.com",
                        30L
                )
        );

        verify(lessonProgressRepository, never())
                .save(any(LessonProgress.class));
    }

    @Test
    void getCourseProgressCalculatesPercentageCorrectly() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(true);

        when(lessonRepository.countBySection_Course_Id(10L))
                .thenReturn(5L);

        when(lessonProgressRepository
                .countByUser_IdAndLesson_Section_Course_IdAndCompletedTrue(
                        1L, 10L
                ))
                .thenReturn(2L);

        CourseProgressResponse response =
                service.getCourseProgress("student@test.com", 10L);

        assertEquals(10L, response.courseId());
        assertEquals(5L, response.totalLessons());
        assertEquals(2L, response.completedLessons());
        assertEquals(40.0, response.progressPercentage());
    }

    @Test
    void getCourseProgressRejectsStudentWhoIsNotEnrolled() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(false);

        assertThrows(
                BadRequestException.class,
                () -> service.getCourseProgress(
                        "student@test.com",
                        10L
                )
        );

        verify(lessonRepository, never())
                .countBySection_Course_Id(anyLong());

        verify(lessonProgressRepository, never())
                .countByUser_IdAndLesson_Section_Course_IdAndCompletedTrue(
                        anyLong(), anyLong()
                );
    }

    @Test
    void getCourseProgressReturnsZeroForCourseWithoutLessons() {

        when(userRepository.findByEmail("student@test.com"))
                .thenReturn(Optional.of(student));

        when(courseRepository.findById(10L))
                .thenReturn(Optional.of(course));

        when(enrolmentRepository.existsByStudentIdAndCourseId(1L, 10L))
                .thenReturn(true);

        when(lessonRepository.countBySection_Course_Id(10L))
                .thenReturn(0L);

        when(lessonProgressRepository
                .countByUser_IdAndLesson_Section_Course_IdAndCompletedTrue(
                        1L, 10L
                ))
                .thenReturn(0L);

        CourseProgressResponse response =
                service.getCourseProgress("student@test.com", 10L);

        assertEquals(0L, response.totalLessons());
        assertEquals(0L, response.completedLessons());
        assertEquals(0.0, response.progressPercentage());
    }
}
