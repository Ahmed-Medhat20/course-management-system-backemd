package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.CourseRequest;
import com.ahmedmedhat.course_management_system.dto.CourseResponse;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.*;
import com.ahmedmedhat.course_management_system.specification.CourseSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseAuthorizationService  courseAuthorizationService;
    private final EnrolmentRepository enrolmentRepository;
    private final ReviewRepository reviewRepository;
    private final SectionRepository sectionRepository;

    public CourseServiceImpl(
            UserRepository userRepository,
            CourseRepository courseRepository,
            CourseAuthorizationService courseAuthorizationService,
            EnrolmentRepository enrolmentRepository,
            ReviewRepository reviewRepository,
            SectionRepository sectionRepository) {

        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.courseAuthorizationService = courseAuthorizationService;
        this.enrolmentRepository = enrolmentRepository;
        this.reviewRepository = reviewRepository;
        this.sectionRepository = sectionRepository;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest courseRequest,String currentUserEmail) {

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User instructor;

        if (actor.getRole()==Role.ADMIN) {

             instructor  = userRepository.findById(courseRequest.instructorId()).
                    orElseThrow(()-> new ResourceNotFoundException("Instructor not found with ID: "
                            +courseRequest.instructorId()));

            if (instructor.getRole() != Role.INSTRUCTOR) {
                throw new BadRequestException("The specified user is not a Instructor");
            }
        }

        else {

            instructor = actor;
        }
        Course course = new Course();
        course.setTitle(courseRequest.title());
        course.setInstructor(instructor);
        course.setDescription(courseRequest.description());
        course.setPrice(courseRequest.price());

        Course createdCourse = courseRepository.save(course);

        return mapToCourseResponse(createdCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseResponse> getAllCourses(Pageable pageable) {

        return courseRepository.findAll(pageable)
                .map(this::mapToCourseResponse);
    }

    @Override
    @Transactional()
    public List<CourseResponse> saveAllCourses(List<CourseRequest> courseRequests,
                                               String currentUserEmail) {

        List<CourseResponse> courseResponses = new ArrayList<>();

        for (CourseRequest courseRequest : courseRequests) {
            courseResponses.add(createCourse(courseRequest, currentUserEmail));
        }
        return courseResponses;
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse findCourseById(Long id) {

       Course course = courseRepository.findById(id).
                orElseThrow(()-> new ResourceNotFoundException("Course not found with ID: "+ id));

       return mapToCourseResponse(course);
    }

    @Override
    @Transactional
    public CourseResponse updateCourseById(Long id, CourseRequest courseRequest,
                                           String currentUserEmail) {

        Course course = courseRepository.findById(id).
                orElseThrow(()-> new ResourceNotFoundException("Course not found with ID: "+ id));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(()-> new ResourceNotFoundException("User not found."));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(course, actor);

        course.setTitle(courseRequest.title());
        course.setDescription(courseRequest.description());
        course.setPrice(courseRequest.price());

        if (actor.getRole() == Role.ADMIN) {

            User instructor = userRepository.findById(courseRequest.instructorId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Instructor not found with ID: " + courseRequest.instructorId()));


            if (instructor.getRole() != Role.INSTRUCTOR) {
                throw new BadRequestException(
                        "Courses must be assigned to instructors only.");
            }

            course.setInstructor(instructor);

        } else if (!courseRequest.instructorId().equals(actor.getId())) {

            throw new AccessDeniedException(
                    "Instructors cannot reassign courses to another user");
        }

        return mapToCourseResponse(courseRepository.save(course));
    }

    @Override
    @Transactional
    public void deleteCourseById(Long id, String currentUserEmail) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course not found with ID: " + id));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found"));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(
                course, actor);

        if (enrolmentRepository.existsByCourse_Id(id)) {
            throw new BadRequestException(
                    "Cannot delete this course because students are enrolled in it.");
        }

        if (reviewRepository.existsByCourse_Id(id)) {
            throw new BadRequestException(
                    "Cannot delete this course because it has reviews.");
        }

        if (sectionRepository.existsByCourse_Id(id)) {
            throw new BadRequestException(
                    "Cannot delete this course because it contains sections. " +
                            "Delete its sections first.");
        }

        courseRepository.delete(course);
    }

    @Override
    public Page<CourseResponse> searchCourses(String title,
                                              Long instructorId,
                                              BigDecimal minPrice,
                                              BigDecimal maxPrice,
                                              Pageable pageable) {

        if(minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {

            throw new BadRequestException("Minimum price can't be greater than maximum price");
        }

        if (instructorId != null && instructorId <=0) {

            throw new BadRequestException("Instructor id must be positive");
        }
        
        if (instructorId!=null && userRepository.findById(instructorId).isEmpty()) {

            throw new ResourceNotFoundException("Instructor not found with ID: "+ instructorId);
        }

        if (minPrice != null && minPrice.signum() < 0) {

            throw new BadRequestException("Minimum price can't be negative");
        }

        if (maxPrice != null && maxPrice.signum() < 0) {

            throw new BadRequestException("Maximum price can't be negative");
        }

        return courseRepository.findAll(
                CourseSpecification.withFilters(
                        title,instructorId,minPrice,maxPrice)
                ,pageable).map(this::mapToCourseResponse);

    }


    CourseResponse mapToCourseResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getPrice(),
                course.getInstructor().getId(),
                course.getInstructor().getFirstName()+ " " + course.getInstructor().getLastName(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }


}
