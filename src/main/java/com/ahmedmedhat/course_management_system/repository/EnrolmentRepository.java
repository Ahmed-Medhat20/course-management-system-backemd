package com.ahmedmedhat.course_management_system.repository;

import com.ahmedmedhat.course_management_system.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EnrolmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long UserId, Long courseId);

    List<Enrollment> findByStudentId(Long UserId);

    List<Enrollment> findByCourseId(Long CourseId);

    void deleteByStudentIdAndCourseId(Long StudentId, Long CourseId);




    boolean existsByCourse_Id(Long courseId);
}
