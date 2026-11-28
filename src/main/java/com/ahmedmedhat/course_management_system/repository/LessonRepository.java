package com.ahmedmedhat.course_management_system.repository;

import com.ahmedmedhat.course_management_system.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findAllBySectionIdOrderByLessonOrderAsc(Long sectionId);

    boolean existsBySection_IdAndLessonOrder(
            Long sectionId,
            Integer lessonOrder
    );






    boolean existsBySection_IdAndLessonOrderAndIdNot(
            Long sectionId,
            Integer lessonOrder,
            Long lessonId
    );

    boolean existsBySection_Id(Long sectionId);

    long countBySection_Course_Id(Long courseId);
}

