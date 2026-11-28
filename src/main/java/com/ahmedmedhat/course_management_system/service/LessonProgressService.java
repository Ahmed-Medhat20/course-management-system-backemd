package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.CourseProgressResponse;
import com.ahmedmedhat.course_management_system.dto.LessonProgressResponse;

public interface LessonProgressService {

    LessonProgressResponse markLessonCompleted(
            String currentUserEmail,
            Long lessonId
    );

    CourseProgressResponse getCourseProgress(
            String currentUserEmail,
            Long courseId
    );
}
