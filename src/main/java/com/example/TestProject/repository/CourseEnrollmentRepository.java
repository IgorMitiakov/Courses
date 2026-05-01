package com.example.TestProject.repository;

import com.example.TestProject.model.CourseEnrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseEnrollmentRepository extends JpaRepository<CourseEnrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @EntityGraph(attributePaths = {"course", "course.category", "course.instructor"})
    List<CourseEnrollment> findByStudentIdOrderByEnrolledAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "course", "course.category", "course.instructor"})
    Optional<CourseEnrollment> findById(Long id);
}
