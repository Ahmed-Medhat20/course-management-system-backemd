package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.CourseRequest;
import com.ahmedmedhat.course_management_system.dto.CourseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CourseRequest courseRequest,String currentUserEmail);

    Page<CourseResponse> getAllCourses(Pageable pageable);

    List<CourseResponse> saveAllCourses(List<CourseRequest> courseRequests,String currentUserEmail);

    CourseResponse findCourseById(Long id);

    CourseResponse updateCourseById(Long id, CourseRequest courseRequest,String CurrentUserEmail);

    void deleteCourseById(Long id,String CurrentUserEmail);

    Page<CourseResponse> searchCourses(
                            String title,
                            Long instructorId,
                            BigDecimal minPrice,
                            BigDecimal maxPrice,
                            Pageable pageable);
}
