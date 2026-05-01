package com.example.TestProject.service;

import com.example.TestProject.dto.assignment.AssignmentRequest;
import com.example.TestProject.dto.assignment.AssignmentResponse;
import com.example.TestProject.exception.ResourceNotFoundException;
import com.example.TestProject.mapper.PlatformMapper;
import com.example.TestProject.model.AppUser;
import com.example.TestProject.model.Assignment;
import com.example.TestProject.model.Course;
import com.example.TestProject.model.Lesson;
import com.example.TestProject.repository.AssignmentRepository;
import com.example.TestProject.security.AppUserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonService lessonService;
    private final UserService userService;
    private final PlatformMapper platformMapper;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             LessonService lessonService,
                             UserService userService,
                             PlatformMapper platformMapper) {
        this.assignmentRepository = assignmentRepository;
        this.lessonService = lessonService;
        this.userService = userService;
        this.platformMapper = platformMapper;
    }

    @Transactional
    public AssignmentResponse createAssignment(Long lessonId, AssignmentRequest request, AppUserPrincipal principal) {
        Lesson lesson = lessonService.getRequiredLesson(lessonId);
        assertCanManageLesson(lesson, principal);

        Assignment assignment = new Assignment();
        applyRequest(assignment, request, lesson);
        return platformMapper.toAssignmentResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public AssignmentResponse updateAssignment(Long lessonId,
                                               Long assignmentId,
                                               AssignmentRequest request,
                                               AppUserPrincipal principal) {
        Lesson lesson = lessonService.getRequiredLesson(lessonId);
        assertCanManageLesson(lesson, principal);

        Assignment assignment = assignmentRepository.findByIdAndLessonId(assignmentId, lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Задание не найдено"));

        applyRequest(assignment, request, lesson);
        return platformMapper.toAssignmentResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public void deleteAssignment(Long lessonId, Long assignmentId, AppUserPrincipal principal) {
        Lesson lesson = lessonService.getRequiredLesson(lessonId);
        assertCanManageLesson(lesson, principal);

        Assignment assignment = assignmentRepository.findByIdAndLessonId(assignmentId, lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Задание не найдено"));

        assignmentRepository.delete(assignment);
    }

    private void assertCanManageLesson(Lesson lesson, AppUserPrincipal principal) {
        AppUser currentUser = userService.getCurrentUserEntity(principal);
        Course course = lesson.getCourse();
        userService.assertCanManageCourse(course, currentUser);
    }

    private void applyRequest(Assignment assignment, AssignmentRequest request, Lesson lesson) {
        assignment.setLesson(lesson);
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setMaxScore(request.maxScore());
    }
}
