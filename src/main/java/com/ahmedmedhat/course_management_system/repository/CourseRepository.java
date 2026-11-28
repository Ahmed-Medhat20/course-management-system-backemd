package com.ahmedmedhat.course_management_system.repository;

import com.ahmedmedhat.course_management_system.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course,Long>,
        JpaSpecificationExecutor<Course> {
}
