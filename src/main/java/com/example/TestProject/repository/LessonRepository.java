package com.example.TestProject.repository;

import com.example.TestProject.model.Lesson;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @EntityGraph(attributePaths = {"course"})
    List<Lesson> findByCourseIdOrderByPositionAsc(Long courseId);

    @EntityGraph(attributePaths = {"course"})
    Optional<Lesson> findByIdAndCourseId(Long lessonId, Long courseId);
}
