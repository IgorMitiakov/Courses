package com.example.TestProject.service;

import com.example.TestProject.dto.assignment.AssignmentResponse;
import com.example.TestProject.dto.lesson.LessonRequest;
import com.example.TestProject.dto.lesson.LessonResponse;
import com.example.TestProject.exception.ResourceNotFoundException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.Lesson;
import com.example.TestProject.repository.AssignmentRepository;
import com.example.TestProject.repository.LessonRepository;
import com.example.TestProject.security.AppUserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final CourseService courseService;
    private final UserService userService;
    private final PlatformMapper platformMapper;

    public LessonService(LessonRepository lessonRepository,
                         AssignmentRepository assignmentRepository,
                         CourseService courseService,
                         UserService userService,
                         PlatformMapper platformMapper) {
        this.lessonRepository = lessonRepository;
        this.assignmentRepository = assignmentRepository;
        this.courseService = courseService;
        this.userService = userService;
        this.platformMapper = platformMapper;
    }

    @Transactional
    public LessonResponse createLesson(Long courseId, LessonRequest request, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        Course course = courseService.getRequiredCourse(courseId);
        userService.assertCanManageCourse(course, currentUser);

        Lesson lesson = new Lesson();
        applyRequest(lesson, request, course);
        return platformMapper.toLessonResponse(lessonRepository.save(lesson), List.of());
    }

    @Transactional
    public LessonResponse updateLesson(Long courseId, Long lessonId, LessonRequest request, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        Course course = courseService.getRequiredCourse(courseId);
        userService.assertCanManageCourse(course, currentUser);

        Lesson lesson = lessonRepository.findByIdAndCourseId(lessonId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Урок не найден"));

        applyRequest(lesson, request, course);

        List<AssignmentResponse> assignments = assignmentRepository.findByLessonIdOrderByDueDateAscIdAsc(lesson.getId())
                .stream()
                .map(platformMapper::toAssignmentResponse)
                .toList();

        return platformMapper.toLessonResponse(lessonRepository.save(lesson), assignments);
    }

    @Transactional
    public void deleteLesson(Long courseId, Long lessonId, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        Course course = courseService.getRequiredCourse(courseId);
        userService.assertCanManageCourse(course, currentUser);

        Lesson lesson = lessonRepository.findByIdAndCourseId(lessonId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Урок не найден"));
        lessonRepository.delete(lesson);
    }

    @Transactional(readOnly = true)
    public Lesson getRequiredLesson(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Урок не найден"));
    }

    private void applyRequest(Lesson lesson, LessonRequest request, Course course) {
        lesson.setCourse(course);
        lesson.setTitle(request.title());
        lesson.setSummary(request.summary());
        lesson.setContent(request.content());
        lesson.setVideoUrl(request.videoUrl());
        lesson.setPosition(request.position());
    }
}
