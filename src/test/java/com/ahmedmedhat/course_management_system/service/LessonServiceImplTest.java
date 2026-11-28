package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.UpdateLessonRequest;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Lesson;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.Section;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.repository.LessonRepository;
import com.ahmedmedhat.course_management_system.repository.SectionRepository;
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
class LessonServiceImplTest {
    @Mock SectionRepository sectionRepository;
    @Mock LessonRepository lessonRepository;
    @Mock UserRepository userRepository;
    @Mock CourseAuthorizationService authorizationService;
    @InjectMocks LessonServiceImpl service;

    private Lesson lesson;
    private User instructor;

    @BeforeEach
    void setUp() {
        instructor = new User("Test", "Instructor", "instructor@test.com", "encoded", Role.INSTRUCTOR);
        instructor.setId(7L);
        Course course = new Course("Java", "Description", BigDecimal.TEN, instructor, null, null);
        course.setId(11L);
        Section section = new Section();
        section.setId(21L);
        section.setCourse(course);
        lesson = new Lesson();
        lesson.setId(31L);
        lesson.setTitle("Variables");
        lesson.setLessonOrder(1000);
        lesson.setSection(section);
    }

    @Test
    void updateLessonAllowsKeepingItsExistingOrderEvenForIntegerOutsideCacheRange() {
        when(lessonRepository.findById(31L)).thenReturn(Optional.of(lesson));
        when(userRepository.findByEmail("instructor@test.com")).thenReturn(Optional.of(instructor));
        when(lessonRepository.existsBySection_IdAndLessonOrderAndIdNot(21L, 1000, 31L)).thenReturn(false);
        when(lessonRepository.save(lesson)).thenReturn(lesson);

        var response = service.updateLesson(31L,
                new UpdateLessonRequest("Variables updated", "Content", null, 10, Integer.valueOf(1000)),
                "instructor@test.com");

        assertEquals("Variables updated", response.title());
        assertEquals(1000, response.lessonOrder());
        verify(lessonRepository).save(lesson);
    }

    @Test
    void updateLessonRejectsOrderAlreadyUsedByAnotherLesson() {
        when(lessonRepository.findById(31L)).thenReturn(Optional.of(lesson));
        when(userRepository.findByEmail("instructor@test.com")).thenReturn(Optional.of(instructor));
        when(lessonRepository.existsBySection_IdAndLessonOrderAndIdNot(21L, 2, 31L)).thenReturn(true);

        assertThrows(DuplicateResource.class, () -> service.updateLesson(31L,
                new UpdateLessonRequest("Duplicate", "", null, null, 2), "instructor@test.com"));
        verify(lessonRepository, never()).save(any());
    }
}
