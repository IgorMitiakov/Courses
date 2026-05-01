package com.example.TestProject.service;

import com.example.TestProject.dto.assignment.AssignmentResponse;
import com.example.TestProject.dto.course.CourseDetailsResponse;
import com.example.TestProject.dto.course.CourseRequest;
import com.example.TestProject.dto.course.CourseSummaryResponse;
import com.example.TestProject.dto.lesson.LessonResponse;
import com.example.TestProject.exception.ResourceNotFoundException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Category;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.Lesson;
import com.example.TestProject.repository.AssignmentRepository;
import com.example.TestProject.repository.CourseRepository;
import com.example.TestProject.repository.LessonRepository;
import com.example.TestProject.security.AppUserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final CategoryService categoryService;
    private final UserService userService;
    private final PlatformMapper platformMapper;

    public CourseService(CourseRepository courseRepository,
                         LessonRepository lessonRepository,
                         AssignmentRepository assignmentRepository,
                         CategoryService categoryService,
                         UserService userService,
                         PlatformMapper platformMapper) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.categoryService = categoryService;
        this.userService = userService;
        this.platformMapper = platformMapper;
    }

    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getPublishedCourses(Long categoryId, String search) {
        List<Course> courses = categoryId == null
                ? courseRepository.findByPublishedTrueOrderByCreatedAtDesc()
                : courseRepository.findByPublishedTrueAndCategoryIdOrderByCreatedAtDesc(categoryId);

        return courses.stream()
                .filter(course -> matchesSearch(course, search))
                .map(platformMapper::toCourseSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getAllCoursesForAdmin(Long categoryId, String search, AppUserPrincipal principal) {
        userService.assertAdmin(userService.getCurrentUserEntity(principal));

        return courseRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(course -> categoryId == null || course.getCategory().getId().equals(categoryId))
                .filter(course -> matchesSearch(course, search))
                .map(platformMapper::toCourseSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDetailsResponse getPublishedCourseDetails(Long courseId) {
        Course course = getRequiredCourse(courseId);
        if (!course.isPublished()) {
            throw new ResourceNotFoundException("Курс не найден");
        }

        List<LessonResponse> lessons = lessonRepository.findByCourseIdOrderByPositionAsc(course.getId())
                .stream()
                .map(this::toLessonResponse)
                .toList();

        return new CourseDetailsResponse(platformMapper.toCourseSummary(course), lessons);
    }

    @Transactional(readOnly = true)
    public CourseDetailsResponse getCourseDetailsForAdmin(Long courseId, AppUserPrincipal principal) {
        userService.assertAdmin(userService.getCurrentUserEntity(principal));
        Course course = getRequiredCourse(courseId);

        List<LessonResponse> lessons = lessonRepository.findByCourseIdOrderByPositionAsc(course.getId())
                .stream()
                .map(this::toLessonResponse)
                .toList();

        return new CourseDetailsResponse(platformMapper.toCourseSummary(course), lessons);
    }

    @Transactional
    public CourseSummaryResponse createCourse(CourseRequest request, AppUserPrincipal principal) {
        userService.assertAdmin(userService.getCurrentUserEntity(principal));
        Category category = categoryService.getRequiredCategory(request.categoryId());
        AppUser instructor = userService.getRequiredInstructor(request.instructorId());

        Course course = new Course();
        applyRequest(course, request, category, instructor);
        return platformMapper.toCourseSummary(courseRepository.save(course));
    }

    @Transactional
    public CourseSummaryResponse updateCourse(Long courseId, CourseRequest request, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        Course course = getRequiredCourse(courseId);
        userService.assertCanManageCourse(course, currentUser);

        Category category = categoryService.getRequiredCategory(request.categoryId());
        AppUser instructor = userService.getRequiredInstructor(request.instructorId());
        applyRequest(course, request, category, instructor);
        return platformMapper.toCourseSummary(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(Long courseId, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        Course course = getRequiredCourse(courseId);
        userService.assertCanManageCourse(course, currentUser);
        courseRepository.delete(course);
    }

    @Transactional(readOnly = true)
    public Course getRequiredCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не найден"));
    }

    private LessonResponse toLessonResponse(Lesson lesson) {
        List<AssignmentResponse> assignments = assignmentRepository.findByLessonIdOrderByDueDateAscIdAsc(lesson.getId())
                .stream()
                .map(platformMapper::toAssignmentResponse)
                .toList();
        return platformMapper.toLessonResponse(lesson, assignments);
    }

    private void applyRequest(Course course, CourseRequest request, Category category, AppUser instructor) {
        course.setTitle(request.title());
        course.setShortDescription(request.shortDescription());
        course.setDescription(request.description());
        course.setLevel(request.level());
        course.setDurationHours(request.durationHours());
        course.setPrice(request.price());
        course.setThumbnailUrl(request.thumbnailUrl());
        course.setPublished(request.published());
        course.setCategory(category);
        course.setInstructor(instructor);
    }

    private boolean matchesSearch(Course course, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        String normalizedSearch = search.toLowerCase();
        return course.getTitle().toLowerCase().contains(normalizedSearch)
                || course.getShortDescription().toLowerCase().contains(normalizedSearch)
                || course.getCategory().getName().toLowerCase().contains(normalizedSearch);
    }
}
