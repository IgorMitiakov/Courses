package com.example.TestProject.service;

import com.example.TestProject.dto.enrollment.EnrollmentResponse;
import com.example.TestProject.dto.enrollment.EnrollmentUpdateRequest;
import com.example.TestProject.exception.BusinessRuleException;
import com.example.TestProject.exception.ResourceNotFoundException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.CourseEnrollment;
import com.example.TestProject.model.enums.EnrollmentStatus;
import com.example.TestProject.model.enums.UserRole;
import com.example.TestProject.repository.CourseEnrollmentRepository;
import com.example.TestProject.security.AppUserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnrollmentService {

    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final CourseService courseService;
    private final UserService userService;
    private final PlatformMapper platformMapper;

    public EnrollmentService(CourseEnrollmentRepository courseEnrollmentRepository,
                             CourseService courseService,
                             UserService userService,
                             PlatformMapper platformMapper) {
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.courseService = courseService;
        this.userService = userService;
        this.platformMapper = platformMapper;
    }

    @Transactional
    public EnrollmentResponse enroll(Long courseId, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        if (currentUser.getRole() != UserRole.STUDENT) {
            throw new BusinessRuleException("Записываться на курс может только студент");
        }

        Course course = courseService.getRequiredCourse(courseId);
        if (!course.isPublished()) {
            throw new ResourceNotFoundException("Курс не найден");
        }

        if (courseEnrollmentRepository.existsByStudentIdAndCourseId(currentUser.getId(), courseId)) {
            throw new BusinessRuleException("Пользователь уже записан на этот курс");
        }

        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setStudent(currentUser);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setProgressPercent(0);

        return platformMapper.toEnrollmentResponse(courseEnrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments(AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        return courseEnrollmentRepository.findByStudentIdOrderByEnrolledAtDesc(currentUser.getId())
                .stream()
                .map(platformMapper::toEnrollmentResponse)
                .toList();
    }

    @Transactional
    public EnrollmentResponse updateEnrollment(Long enrollmentId,
                                               EnrollmentUpdateRequest request,
                                               AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        CourseEnrollment enrollment = courseEnrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Запись на курс не найдена"));

        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;
        boolean isOwner = enrollment.getStudent().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Недостаточно прав для изменения прогресса");
        }

        if (request.progressPercent() != null) {
            enrollment.setProgressPercent(request.progressPercent());
            if (request.progressPercent() == 100 && request.status() == null) {
                enrollment.setStatus(EnrollmentStatus.COMPLETED);
            }
        }

        if (request.status() != null) {
            enrollment.setStatus(request.status());
        }

        return platformMapper.toEnrollmentResponse(courseEnrollmentRepository.save(enrollment));
    }
}
