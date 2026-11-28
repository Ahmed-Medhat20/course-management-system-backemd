package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.CourseRequest;
import com.ahmedmedhat.course_management_system.dto.CourseResponse;
import com.ahmedmedhat.course_management_system.service.CourseService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Course management APIs")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService)
    {
        this.courseService = courseService;
    }

    @PreAuthorize("hasAnyRole('INSTRUCTOR','ADMIN')")
    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CourseRequest  courseRequest,
            @AuthenticationPrincipal UserDetails currentUser) {

        CourseResponse response = courseService.createCourse(courseRequest
                ,currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
/*
    @GetMapping
    public ResponseEntity<Page<CourseResponse>> getAllCourses(@PageableDefault(
            size = 10,
            sort = "CreatedAt",
            direction = Sort.Direction.DESC)
           Pageable pageable) {

        Page<CourseResponse> response = courseService.getAllCourses(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

 */

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/bulk")
    public ResponseEntity<List<CourseResponse>> saveCourse(
            @Valid @RequestBody List<CourseRequest> courseRequests,
            @AuthenticationPrincipal UserDetails currentUser) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(courseService.saveAllCourses(courseRequests,
                        currentUser.getUsername()));
    }


    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id){

        CourseResponse response = courseService.findCourseById(id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourseById(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequest courseRequest,
            @AuthenticationPrincipal UserDetails currentUser) {

        CourseResponse response = courseService.updateCourseById(
                id, courseRequest, currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourseById(
            @PathVariable Long id,@AuthenticationPrincipal UserDetails currentUser
                                                 )  {

        courseService.deleteCourseById(id, currentUser.getUsername());

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<CourseResponse>> getAllCourses(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        Page<CourseResponse> response = courseService.searchCourses(title, instructorId,
                minPrice, maxPrice, pageable);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


}
