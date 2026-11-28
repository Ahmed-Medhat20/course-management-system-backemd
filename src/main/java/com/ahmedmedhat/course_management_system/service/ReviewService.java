package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.ReviewRequest;
import com.ahmedmedhat.course_management_system.dto.ReviewResponse;

import java.util.List;

public interface ReviewService {

    ReviewResponse submitReview(Long id,ReviewRequest reviewRequest,String currentUserEmail);

    ReviewResponse updateReview(Long id,ReviewRequest reviewRequest,String currentUserEmail);

    ReviewResponse findById(Long id);

    List<ReviewResponse> findByCourseId(Long CourseId);

    List<ReviewResponse> findByStudentId(Long StudentId);

    void deleteReview(Long id,String currentUserEmail);

}
