package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.SectionRequest;
import com.ahmedmedhat.course_management_system.dto.SectionResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateSectionRequest;

import java.util.List;

public interface SectionService {

     SectionResponse createSection(SectionRequest sectionRequest,String currentUserEmail);

     List<SectionResponse> createMultipleSections(List<SectionRequest> sectionRequests,String currentUserEmail);

     SectionResponse getSection(Long id);

     List<SectionResponse> getSectionsByCourseId(Long courseId);

     SectionResponse updateSection(Long id, UpdateSectionRequest sectionRequest,String currentUserEmail);

     void deleteSection(Long id,String currentUserEmail);

}
