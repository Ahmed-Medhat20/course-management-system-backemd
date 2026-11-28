package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.LessonRequest;
import com.ahmedmedhat.course_management_system.dto.LessonResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateLessonRequest;
import com.ahmedmedhat.course_management_system.entity.Lesson;
import com.ahmedmedhat.course_management_system.entity.Section;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.LessonProgressRepository;
import com.ahmedmedhat.course_management_system.repository.LessonRepository;
import com.ahmedmedhat.course_management_system.repository.SectionRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {

    private final SectionRepository sectionRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;
    private final CourseAuthorizationService courseAuthorizationService;
    private final LessonProgressRepository lessonProgressRepository;

    public LessonServiceImpl(
            SectionRepository sectionRepository,
            LessonRepository lessonRepository,
            UserRepository userRepository,
            CourseAuthorizationService courseAuthorizationService,
            LessonProgressRepository lessonProgressRepository) {

        this.sectionRepository = sectionRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.lessonProgressRepository = lessonProgressRepository;
    }

    @Override
    @Transactional
    public LessonResponse createLesson(
            LessonRequest lessonRequest,
            String currentUserEmail) {

        Section section = sectionRepository.findById(lessonRequest.sectionId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Section not found with id " + lessonRequest.sectionId()));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(
                section.getCourse(), actor);

        if (lessonRepository.existsBySection_IdAndLessonOrder(
                section.getId(), lessonRequest.lessonOrder())) {

            throw new DuplicateResource(
                    "Lesson already exists in this section with order: "
                            + lessonRequest.lessonOrder());
        }

        Lesson lesson = new Lesson();
        lesson.setTitle(lessonRequest.title());
        lesson.setContent(lessonRequest.content());
        lesson.setUrl(lessonRequest.videoUrl());
        lesson.setDurationMinutes(lessonRequest.durationMinutes());
        lesson.setLessonOrder(lessonRequest.lessonOrder());
        lesson.setSection(section);

        Lesson savedLesson = lessonRepository.save(lesson);

        return mapToLessonResponse(savedLesson);
    }

    @Override
    @Transactional
    public List<LessonResponse> createMultipleLessons(
            List<LessonRequest> lessonRequests,
            String currentUserEmail) {

        List<LessonResponse> lessonResponses = new ArrayList<>();

        for (LessonRequest lessonRequest : lessonRequests) {
            lessonResponses.add(createLesson(lessonRequest, currentUserEmail));
        }

        return lessonResponses;
    }

    @Override
    @Transactional(readOnly = true)
    public LessonResponse findLessonById(Long lessonId) {

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson not found with id " + lessonId));

        return mapToLessonResponse(lesson);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LessonResponse> findAllBySectionId(Long sectionId) {

        sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Section not found with id " + sectionId));

        return lessonRepository.findAllBySectionIdOrderByLessonOrderAsc(sectionId)
                .stream()
                .map(this::mapToLessonResponse)
                .toList();
    }

    @Override
    @Transactional
    public LessonResponse updateLesson(
            Long lessonId,
            UpdateLessonRequest lessonRequest,
            String currentUserEmail) {

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson not found with id: " + lessonId));

        Section section = lesson.getSection();

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(
                section.getCourse(), actor);

        boolean orderAlreadyUsed =
                lessonRepository.existsBySection_IdAndLessonOrderAndIdNot(
                        section.getId(),
                        lessonRequest.lessonOrder(),
                        lessonId
                );

        if (orderAlreadyUsed) {
            throw new DuplicateResource(
                    "Lesson already exists in this section with order: "
                            + lessonRequest.lessonOrder());
        }

        lesson.setTitle(lessonRequest.title());
        lesson.setContent(lessonRequest.content());
        lesson.setUrl(lessonRequest.videoUrl());
        lesson.setDurationMinutes(lessonRequest.durationMinutes());
        lesson.setLessonOrder(lessonRequest.lessonOrder());

        Lesson savedLesson = lessonRepository.save(lesson);

        return mapToLessonResponse(savedLesson);
    }

    @Override
    @Transactional
    public void deleteLesson(Long lessonId, String currentUserEmail) {

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Lesson not found with id: " + lessonId));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(
                lesson.getSection().getCourse(), actor);

        if (lessonProgressRepository.existsByLesson_Id(lessonId)) {
            throw new BadRequestException(
                    "Cannot delete this lesson because students have progress records for it.");
        }

        lessonRepository.delete(lesson);
    }

    private LessonResponse mapToLessonResponse(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getContent(),
                lesson.getUrl(),
                lesson.getDurationMinutes(),
                lesson.getLessonOrder(),
                lesson.getSection().getId(),
                lesson.getCreatedAt()
        );
    }
}
