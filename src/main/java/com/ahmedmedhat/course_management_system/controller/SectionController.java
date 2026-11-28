package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.SectionRequest;
import com.ahmedmedhat.course_management_system.dto.SectionResponse;
import com.ahmedmedhat.course_management_system.dto.UpdateSectionRequest;
import com.ahmedmedhat.course_management_system.service.SectionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/sections")
@Tag(name = "Sections", description = "Course section management APIs")
@SecurityRequirement(name = "bearerAuth")
public class SectionController {

    private final SectionService sectionService;

    public SectionController(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping
    public ResponseEntity<SectionResponse> createSection(
            @Valid @RequestBody SectionRequest sectionRequest,
            @AuthenticationPrincipal UserDetails currentUser) {

        SectionResponse response = sectionService.createSection(sectionRequest,currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PostMapping("/bulk")
    public ResponseEntity<List<SectionResponse>> createMultipleSections(
            @Valid @RequestBody List<SectionRequest> sectionRequest,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sectionService.createMultipleSections(sectionRequest,currentUser.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SectionResponse> getSection(@PathVariable Long id) {

        SectionResponse response = sectionService.getSection(id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<List<SectionResponse>> getSectionsByCourseId(@PathVariable Long courseId) {

        List<SectionResponse> sections = sectionService.getSectionsByCourseId(courseId);
        return ResponseEntity.status(HttpStatus.OK).body(sections);
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @PutMapping("/{id}")
    public ResponseEntity<SectionResponse> updateSection(
            @Valid @RequestBody UpdateSectionRequest sectionRequest, @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        SectionResponse response = sectionService.updateSection(id,sectionRequest,currentUser.getUsername());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long id,@AuthenticationPrincipal UserDetails currentUser) {

        sectionService.deleteSection(id, currentUser.getUsername());

        return ResponseEntity.noContent().build();
    }
}
