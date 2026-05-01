package com.example.TestProject.mapper;

import com.example.TestProject.dto.assignment.AssignmentResponse;
import com.example.TestProject.dto.category.CategoryResponse;
import com.example.TestProject.dto.course.CourseSummaryResponse;
import com.example.TestProject.dto.enrollment.EnrollmentResponse;
import com.example.TestProject.dto.lesson.LessonResponse;
import com.example.TestProject.dto.user.UserProfileResponse;
import com.example.TestProject.dto.user.UserSummaryResponse;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Assignment;
import com.example.TestProject.model.Category;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.CourseEnrollment;
import com.example.TestProject.model.Lesson;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlatformMapper {

    public UserSummaryResponse toUserSummary(AppUser user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public UserProfileResponse toUserProfile(AppUser user, List<EnrollmentResponse> enrollments) {
        return new UserProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt(),
                enrollments
        );
    }

    public CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getSlug()
        );
    }

    public CourseSummaryResponse toCourseSummary(Course course) {
        return new CourseSummaryResponse(
                course.getId(),
                course.getTitle(),
                course.getShortDescription(),
                course.getDescription(),
                course.getLevel().name(),
                course.getDurationHours(),
                course.getPrice(),
                course.getThumbnailUrl(),
                course.isPublished(),
                course.getCreatedAt(),
                toCategoryResponse(course.getCategory()),
                toUserSummary(course.getInstructor())
        );
    }

    public AssignmentResponse toAssignmentResponse(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDueDate(),
                assignment.getMaxScore()
        );
    }

    public LessonResponse toLessonResponse(Lesson lesson, List<AssignmentResponse> assignments) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getSummary(),
                lesson.getContent(),
                lesson.getVideoUrl(),
                lesson.getPosition(),
                assignments
        );
    }

    public EnrollmentResponse toEnrollmentResponse(CourseEnrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                enrollment.getCourse().getCategory().getName(),
                enrollment.getCourse().getInstructor().getFullName(),
                enrollment.getStatus().name(),
                enrollment.getProgressPercent(),
                enrollment.getEnrolledAt()
        );
    }
}
