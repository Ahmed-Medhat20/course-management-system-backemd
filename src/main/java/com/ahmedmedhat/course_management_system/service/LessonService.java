package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.LessonRequest;
import com.ahmedmedhat.course_management_system.dto.LessonResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateLessonRequest;
import com.ahmedmedhat.course_management_system.entity.Lesson;

import java.util.List;

public interface LessonService {

    LessonResponse createLesson(LessonRequest lessonRequest,String currentUserEmail);

    List<LessonResponse> createMultipleLessons(List<LessonRequest> lessonRequests,String currentUserEmail);

    LessonResponse findLessonById(Long lessonId);

    List<LessonResponse> findAllBySectionId(Long sectionId);

    LessonResponse updateLesson(Long lessonId, UpdateLessonRequest lessonRequest, String currentUserEmail);

    void deleteLesson(Long lessonId,String currentUserEmail);

}
