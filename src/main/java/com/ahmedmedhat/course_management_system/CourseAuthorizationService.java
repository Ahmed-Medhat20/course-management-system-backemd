package com.ahmedmedhat.course_management_system;

import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class CourseAuthorizationService {

    public void verifyCourseOwnershipOrAdmin(Course course, User actor) {

        boolean isAdmin = actor.getRole() == Role.ADMIN;
        boolean isOwner = course.getInstructor().getId()
                .equals(actor.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "Instructors can only modify their own courses");
        }
    }
}
