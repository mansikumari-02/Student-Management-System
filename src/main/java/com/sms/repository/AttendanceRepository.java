package com.sms.repository;

import com.sms.entity.Attendance;
import com.sms.entity.Attendance.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Attendance entity.
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    /**
     * Find all attendance records for a specific student.
     */
    List<Attendance> findByStudentIdOrderByDateDesc(Long studentId);

    /**
     * Find attendance for a student on a specific date.
     */
    Optional<Attendance> findByStudentIdAndDate(Long studentId, LocalDate date);

    /**
     * Find all attendance records for a specific date.
     */
    List<Attendance> findByDateOrderByStudentNameAsc(LocalDate date);

    /**
     * Count total days attended (PRESENT) for a student.
     */
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.status = 'PRESENT'")
    long countPresentByStudentId(@Param("studentId") Long studentId);

    /**
     * Count total attendance records for a student.
     */
    long countByStudentId(Long studentId);

    /**
     * Find attendance by student and date range.
     */
    @Query("SELECT a FROM Attendance a WHERE a.student.id = :studentId " +
           "AND a.date BETWEEN :startDate AND :endDate ORDER BY a.date DESC")
    List<Attendance> findByStudentIdAndDateRange(
        @Param("studentId") Long studentId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Get all attendance records ordered by date descending.
     */
    List<Attendance> findAllByOrderByDateDesc();

    /**
     * Count attendance by status for a specific student.
     */
    long countByStudentIdAndStatus(Long studentId, AttendanceStatus status);
}
