package com.example.TestProject.repository;

import com.example.TestProject.model.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = {"category", "instructor"})
    List<Course> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"category", "instructor"})
    List<Course> findByPublishedTrueOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"category", "instructor"})
    List<Course> findByPublishedTrueAndCategoryIdOrderByCreatedAtDesc(Long categoryId);

    @Override
    @EntityGraph(attributePaths = {"category", "instructor"})
    Optional<Course> findById(Long id);
}
