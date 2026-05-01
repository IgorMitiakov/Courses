package com.example.TestProject.repository;

import com.example.TestProject.model.Assignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    @EntityGraph(attributePaths = {"lesson", "lesson.course"})
    List<Assignment> findByLessonIdOrderByDueDateAscIdAsc(Long lessonId);

    @EntityGraph(attributePaths = {"lesson", "lesson.course"})
    Optional<Assignment> findByIdAndLessonId(Long id, Long lessonId);
}
