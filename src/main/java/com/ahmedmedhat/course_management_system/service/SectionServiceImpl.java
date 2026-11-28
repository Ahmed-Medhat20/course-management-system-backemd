package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.SectionRequest;
import com.ahmedmedhat.course_management_system.dto.SectionResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateSectionRequest;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Section;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.LessonRepository;
import com.ahmedmedhat.course_management_system.repository.SectionRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SectionServiceImpl implements SectionService {

    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;
    private final CourseAuthorizationService courseAuthorizationService;

    public SectionServiceImpl(
            CourseRepository courseRepository,
            SectionRepository sectionRepository,
            LessonRepository lessonRepository,
            UserRepository userRepository,
            CourseAuthorizationService courseAuthorizationService) {

        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
        this.courseAuthorizationService = courseAuthorizationService;
    }

    @Override
    @Transactional
    public SectionResponse createSection(
            SectionRequest sectionRequest,
            String currentUserEmail) {

        Course course = courseRepository.findById(sectionRequest.courseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found with id: " + sectionRequest.courseId()));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(course, actor);

        if (sectionRepository.existsByCourse_IdAndSectionOrder(
                course.getId(), sectionRequest.sectionOrder())) {

            throw new DuplicateResource(
                    "Section already exists with order: "
                            + sectionRequest.sectionOrder());
        }

        Section section = new Section();
        section.setTitle(sectionRequest.title());
        section.setDescription(sectionRequest.description());
        section.setSectionOrder(sectionRequest.sectionOrder());
        section.setCourse(course);

        Section savedSection = sectionRepository.save(section);

        return mapToSectionResponse(savedSection);
    }

    @Override
    @Transactional
    public List<SectionResponse> createMultipleSections(
            List<SectionRequest> sectionRequests,
            String currentUserEmail) {

        List<SectionResponse> sectionResponses = new ArrayList<>();

        for (SectionRequest sectionRequest : sectionRequests) {
            sectionResponses.add(createSection(sectionRequest, currentUserEmail));
        }

        return sectionResponses;
    }

    @Override
    @Transactional(readOnly = true)
    public SectionResponse getSection(Long id) {

        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Section not found with id: " + id));

        return mapToSectionResponse(section);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionResponse> getSectionsByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException(
                    "Course not found with id: " + courseId);
        }

        return sectionRepository.findAllByCourseIdOrderBySectionOrderAsc(courseId)
                .stream()
                .map(this::mapToSectionResponse)
                .toList();
    }

    @Override
    @Transactional
    public SectionResponse updateSection(
            Long id,
            UpdateSectionRequest sectionRequest,
            String currentUserEmail) {

        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Section not found with id: " + id));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(
                section.getCourse(), actor);

        boolean orderAlreadyUsed =
                sectionRepository.existsByCourse_IdAndSectionOrderAndIdNot(
                        section.getCourse().getId(),
                        sectionRequest.sectionOrder(),
                        id
                );

        if (orderAlreadyUsed) {
            throw new DuplicateResource(
                    "Section already exists with order: "
                            + sectionRequest.sectionOrder());
        }

        section.setTitle(sectionRequest.title());
        section.setDescription(sectionRequest.description());
        section.setSectionOrder(sectionRequest.sectionOrder());

        Section updatedSection = sectionRepository.save(section);

        return mapToSectionResponse(updatedSection);
    }

    @Override
    @Transactional
    public void deleteSection(Long id, String currentUserEmail) {

        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Section not found with id: " + id));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(
                section.getCourse(), actor);

        if (lessonRepository.existsBySection_Id(id)) {
            throw new BadRequestException(
                    "Cannot delete a section that still contains lessons.");
        }

        sectionRepository.delete(section);
    }

    private SectionResponse mapToSectionResponse(Section section) {
        return new SectionResponse(
                section.getId(),
                section.getTitle(),
                section.getDescription(),
                section.getSectionOrder(),
                section.getCourse().getId(),
                section.getCreatedAt()
        );
    }
}
