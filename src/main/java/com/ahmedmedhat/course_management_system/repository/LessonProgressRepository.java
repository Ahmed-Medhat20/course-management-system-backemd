package com.ahmedmedhat.course_management_system.repository;

import com.ahmedmedhat.course_management_system.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    Optional<LessonProgress> findByUser_IdAndLesson_Id(
            Long userId,
            Long lessonId
    );

    long countByUser_IdAndLesson_Section_Course_IdAndCompletedTrue(
            Long userId,
            Long courseId
    );



    boolean existsByLesson_Id(Long lessonId);
}
