package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.EnrollmentRequest;
import com.ahmedmedhat.course_management_system.dto.EnrollmentResponse;
import com.ahmedmedhat.course_management_system.entity.Enrollment;

import java.util.List;

public interface EnrollmentService {

    EnrollmentResponse createEnrollment(String studentEmail, Long courseId);

    List<EnrollmentResponse> getEnrollmentsByStudentEmail(String studentEmail);

    List<EnrollmentResponse> getEnrollmentsByCourseId(Long CourseId,String currentUserEmail);

    void deleteEnrollment(String studentEmail,Long courseId);
}
