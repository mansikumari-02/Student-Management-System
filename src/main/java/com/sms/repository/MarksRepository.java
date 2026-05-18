package com.sms.repository;

import com.sms.entity.Marks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Marks entity.
 */
@Repository
public interface MarksRepository extends JpaRepository<Marks, Long> {

    /**
     * Find all marks for a specific student.
     */
    List<Marks> findByStudentId(Long studentId);

    /**
     * Find marks for a student in a specific subject.
     */
    Optional<Marks> findByStudentIdAndSubject(Long studentId, String subject);

    /**
     * Calculate total marks obtained by a student.
     */
    @Query("SELECT SUM(m.marksObtained) FROM Marks m WHERE m.student.id = :studentId")
    Integer sumMarksObtainedByStudentId(@Param("studentId") Long studentId);

    /**
     * Calculate total maximum marks for a student.
     */
    @Query("SELECT SUM(m.totalMarks) FROM Marks m WHERE m.student.id = :studentId")
    Integer sumTotalMarksByStudentId(@Param("studentId") Long studentId);

    /**
     * Find marks by exam type for a student.
     */
    List<Marks> findByStudentIdAndExamType(Long studentId, String examType);

    /**
     * Get all distinct subjects.
     */
    @Query("SELECT DISTINCT m.subject FROM Marks m ORDER BY m.subject")
    List<String> findDistinctSubjects();

    /**
     * Delete all marks for a student.
     */
    void deleteByStudentId(Long studentId);
}
