package com.example.TestProject.service;

import com.example.TestProject.dto.enrollment.EnrollmentResponse;
import com.example.TestProject.dto.user.UserProfileResponse;
import com.example.TestProject.dto.user.UserSummaryResponse;
import com.example.TestProject.exception.ResourceNotFoundException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.enums.UserRole;
import com.example.TestProject.repository.AppUserRepository;
import com.example.TestProject.repository.CourseEnrollmentRepository;
import com.example.TestProject.security.AppUserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final PlatformMapper platformMapper;

    public UserService(AppUserRepository appUserRepository,
                       CourseEnrollmentRepository courseEnrollmentRepository,
                       PlatformMapper platformMapper) {
        this.appUserRepository = appUserRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.platformMapper = platformMapper;
    }

    @Transactional(readOnly = true)
    public AppUser getCurrentUserEntity(AppUserPrincipal principal) {
        return appUserRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(AppUserPrincipal principal) {
        AppUser currentUser = getCurrentUserEntity(principal);
        List<EnrollmentResponse> enrollments = courseEnrollmentRepository.findByStudentIdOrderByEnrolledAtDesc(currentUser.getId())
                .stream()
                .map(platformMapper::toEnrollmentResponse)
                .toList();

        return platformMapper.toUserProfile(currentUser, enrollments);
    }

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> getInstructorsForAdmin(AppUserPrincipal principal) {
        AppUser currentUser = getCurrentUserEntity(principal);
        assertAdmin(currentUser);

        return appUserRepository.findByRoleOrderByFullNameAsc(UserRole.INSTRUCTOR)
                .stream()
                .map(platformMapper::toUserSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppUser getRequiredInstructor(Long instructorId) {
        AppUser instructor = appUserRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Преподаватель не найден"));

        if (instructor.getRole() != UserRole.INSTRUCTOR) {
            throw new ResourceNotFoundException("Преподаватель не найден");
        }

        return instructor;
    }

    public void assertAdmin(AppUser currentUser) {
        if (currentUser.getRole() != UserRole.ADMIN) {
            throw new AccessDeniedException("РќРµРґРѕСЃС‚Р°С‚РѕС‡РЅРѕ РїСЂР°РІ РґР»СЏ РІС‹РїРѕР»РЅРµРЅРёСЏ РѕРїРµСЂР°С†РёРё");
        }
    }

    public void assertCanManageCourse(Course course, AppUser currentUser) {
        if (currentUser.getRole() == UserRole.ADMIN) {
            return;
        }

        if (currentUser.getRole() == UserRole.INSTRUCTOR && course.getInstructor().getId().equals(currentUser.getId())) {
            return;
        }

        throw new AccessDeniedException("Недостаточно прав для изменения курса");
    }
}
