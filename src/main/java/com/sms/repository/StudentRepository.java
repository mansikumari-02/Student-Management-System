package com.sms.repository;

import com.sms.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Student entity.
 * Extends JpaRepository to provide CRUD operations and custom queries.
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Find student by email address.
     */
    Optional<Student> findByEmail(String email);

    /**
     * Find all active students.
     */
    List<Student> findByIsActiveTrue();

    /**
     * Search students by name (case-insensitive).
     */
    @Query("SELECT s FROM Student s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Student> searchByName(@Param("name") String name);

    /**
     * Search students by course.
     */
    List<Student> findByCourseContainingIgnoreCase(String course);

    /**
     * Paginated search by name or course.
     */
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.course) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Student> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Count total active students.
     */
    long countByIsActiveTrue();

    /**
     * Get distinct courses.
     */
    @Query("SELECT DISTINCT s.course FROM Student s WHERE s.isActive = true")
    List<String> findDistinctCourses();
}
