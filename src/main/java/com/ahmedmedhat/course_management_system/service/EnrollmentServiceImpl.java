package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.CourseAuthorizationService;
import com.ahmedmedhat.course_management_system.dto.CourseSummaryResponse;
import com.ahmedmedhat.course_management_system.dto.EnrollmentRequest;
import com.ahmedmedhat.course_management_system.dto.EnrollmentResponse;
import com.ahmedmedhat.course_management_system.entity.Course;
import com.ahmedmedhat.course_management_system.entity.Enrollment;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.BadRequestException;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.CourseRepository;
import com.ahmedmedhat.course_management_system.repository.EnrolmentRepository;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrolmentRepository enrolmentRepository;
    private final CourseServiceImpl courseServiceImpl;
    private final CourseAuthorizationService  courseAuthorizationService;

    public EnrollmentServiceImpl(UserRepository userRepository
            ,CourseRepository courseRepository
            ,EnrolmentRepository enrolmentRepository, CourseServiceImpl courseServiceImpl,
                                 CourseAuthorizationService courseAuthorizationService)
    {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrolmentRepository = enrolmentRepository;
        this.courseServiceImpl = courseServiceImpl;
        this.courseAuthorizationService = courseAuthorizationService;
    }

    @Override
    @Transactional
    public EnrollmentResponse createEnrollment(
            String studentEmail, Long courseId) {

        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BadRequestException(
                    "Only students can enroll in courses");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with id: " + courseId));

        if (enrolmentRepository.existsByStudentIdAndCourseId(
                student.getId(), course.getId())) {

            throw new DuplicateResource(
                    "Student is already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);

        Enrollment savedEnrollment = enrolmentRepository.save(enrollment);

        return mapToEnrollmentResponse(savedEnrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByStudentEmail(String studentEmail) {

       User student =  userRepository.findByEmail(studentEmail)
               .orElseThrow(()-> new ResourceNotFoundException("Student not found."));

       if(student.getRole()!= Role.STUDENT)
       {
           throw new DuplicateResource("The specified user is not a student");
       }

        return enrolmentRepository.findByStudentId(student.getId())
                .stream().
                map(this::mapToEnrollmentResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollmentsByCourseId(Long CourseId,String currentUserEmail) {

        Course course =  courseRepository.findById(CourseId)
                .orElseThrow(()-> new ResourceNotFoundException("Student not found with id: "
                        +CourseId));

        User actor = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));

        courseAuthorizationService.verifyCourseOwnershipOrAdmin(course, actor);

        return enrolmentRepository.findByCourseId(course.getId())
                .stream().
                map(this::mapToEnrollmentResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteEnrollment(String studentEmail,Long courseId) {

     User student = userRepository.findByEmail(studentEmail)
             .orElseThrow(()-> new ResourceNotFoundException("Student not found. "
                     ));

     if(student.getRole()!= Role.STUDENT)
     {
         throw new DuplicateResource("Only Student can unenroll from courses");
     }

      courseRepository.findById(courseId)
             .orElseThrow(()-> new ResourceNotFoundException("Course not found with id: "
                     +courseId));

     if(!enrolmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId))
     {
         throw new ResourceNotFoundException("Student with id: "+student.getId() +
                 " is not enrolled in course with id: "+courseId);
     }

     enrolmentRepository.deleteByStudentIdAndCourseId(student.getId(), courseId);
    }

    EnrollmentResponse mapToEnrollmentResponse(Enrollment enrollment)
    {
        Course course = enrollment.getCourse();
        CourseSummaryResponse courseSummaryResponse = new CourseSummaryResponse(
                course.getId(),
                course.getTitle(),
                course.getPrice(),
                course.getInstructor().getFirstName()+" "
                        +course.getInstructor().getLastName()
        );

        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getCourse().getId(),
                courseSummaryResponse,
                enrollment.getEnrolledAt()

        );
    }

}
