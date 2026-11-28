package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.UpdateSectionRequest;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Section;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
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
class SectionServiceImplTest {
    @Mock CourseRepository courseRepository;
    @Mock SectionRepository sectionRepository;
    @Mock UserRepository userRepository;
    @Mock LessonRepository lessonRepository;
    @Mock CourseAuthorizationService authorizationService;

    @InjectMocks SectionServiceImpl service;

    private Course course;
    private Section section;
    private User instructor;

    @BeforeEach
    void setUp() {
        instructor = new User("Test", "Instructor", "instructor@test.com", "encoded", Role.INSTRUCTOR);
        instructor.setId(7L);
        course = new Course("Java", "Description", BigDecimal.TEN, instructor, null, null);
        course.setId(11L);
        section = new Section();
        section.setId(21L);
        section.setTitle("Introduction");
        section.setDescription("Intro section");
        section.setSectionOrder(1000);
        section.setCourse(course);
    }

    @Test
    void updateSectionAllowsKeepingItsExistingOrderEvenForIntegerOutsideCacheRange() {
        when(sectionRepository.findById(21L)).thenReturn(Optional.of(section));
        when(userRepository.findByEmail("instructor@test.com")).thenReturn(Optional.of(instructor));
        when(sectionRepository.existsByCourse_IdAndSectionOrderAndIdNot(11L, 1000, 21L)).thenReturn(false);
        when(sectionRepository.save(section)).thenReturn(section);

        var response = service.updateSection(21L,
                new UpdateSectionRequest("Introduction updated", "Updated", Integer.valueOf(1000)),
                "instructor@test.com");

        assertEquals("Introduction updated", response.title());
        assertEquals(1000, response.SectionOrder());
        verify(sectionRepository).save(section);
    }

    @Test
    void updateSectionRejectsOrderAlreadyUsedByAnotherSection() {
        when(sectionRepository.findById(21L)).thenReturn(Optional.of(section));
        when(userRepository.findByEmail("instructor@test.com")).thenReturn(Optional.of(instructor));
        when(sectionRepository.existsByCourse_IdAndSectionOrderAndIdNot(11L, 2, 21L)).thenReturn(true);

        assertThrows(DuplicateResource.class, () -> service.updateSection(21L,
                new UpdateSectionRequest("Duplicate", "", 2), "instructor@test.com"));
        verify(sectionRepository, never()).save(any());
    }

    @Test
    void deleteSectionRejectsSectionThatStillContainsLessons() {
        when(sectionRepository.findById(21L)).thenReturn(Optional.of(section));
        when(userRepository.findByEmail("instructor@test.com")).thenReturn(Optional.of(instructor));
        when(lessonRepository.existsBySection_Id(21L)).thenReturn(true);

        assertThrows(BadRequestException.class,
                () -> service.deleteSection(21L, "instructor@test.com"));
        verify(sectionRepository, never()).delete(any(Section.class));
    }

    @Test
    void deleteSectionDeletesAnEmptyOwnedSection() {
        when(sectionRepository.findById(21L)).thenReturn(Optional.of(section));
        when(userRepository.findByEmail("instructor@test.com")).thenReturn(Optional.of(instructor));
        when(lessonRepository.existsBySection_Id(21L)).thenReturn(false);

        assertDoesNotThrow(() -> service.deleteSection(21L, "instructor@test.com"));
        verify(sectionRepository).delete(section);
    }
}
