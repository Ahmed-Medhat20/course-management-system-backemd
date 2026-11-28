package com.ahmedmedhat.course_management_system.repository;

import com.ahmedmedhat.course_management_system.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SectionRepository extends JpaRepository<Section, Long> {

    List<Section> findAllByCourseIdOrderBySectionOrderAsc(Long courseId);

    boolean existsByCourse_IdAndSectionOrder(
            Long courseId,
            Integer sectionOrder
    );





    boolean existsByCourse_IdAndSectionOrderAndIdNot(
            Long courseId,
            Integer sectionOrder,
            Long sectionId
    );

    boolean existsByCourse_Id(Long courseId);

}

