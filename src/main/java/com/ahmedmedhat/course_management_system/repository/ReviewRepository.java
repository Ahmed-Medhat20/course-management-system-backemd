package com.ahmedmedhat.course_management_system.repository;

import com.ahmedmedhat.course_management_system.entity.Review;
import com.ahmedmedhat.course_management_system.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByCourseId(Long CourseId);

    List<Review> findByStudentId(Long StudentId);

    Optional<Review> findByStudentIdAndCourseId(Long StudentId, Long CourseId);




    boolean existsByCourse_Id(Long courseId);
}
