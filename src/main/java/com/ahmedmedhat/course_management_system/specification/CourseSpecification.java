package com.ahmedmedhat.course_management_system.specification;

import com.ahmedmedhat.course_management_system.entity.Course;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;

public class CourseSpecification {

    public static Specification<Course> withFilters(
            String title,
            Long instructorId,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        return(root, query, criteriaBuilder) ->  {
            List<Predicate> predicates = new ArrayList<>();

            if (title != null && !title.isBlank()) {

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("title")),
                                "%"+ title.trim().toLowerCase() + "%"
                        )
                );
            }
            if (instructorId != null) {

                predicates.add(
                        criteriaBuilder.equal(root.get("instructor").get("id")
                                ,instructorId)
                );
            }
            if (minPrice != null) {

                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(root.get("price"),minPrice)
                );
            }

            if (maxPrice != null) {

                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(root.get("price"),maxPrice)
                );
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0])
            );
        };
    }
}
