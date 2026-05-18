package com.sms.service;

import com.sms.dto.AttendanceDTO;
import com.sms.entity.Attendance;
import com.sms.entity.Attendance.AttendanceStatus;
import com.sms.entity.Student;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service class for Attendance business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private static final Logger logger = LoggerFactory.getLogger(AttendanceService.class);

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    /**
     * Mark attendance for a student on a given date.
     */
    public Attendance markAttendance(AttendanceDTO dto) {
        logger.info("Marking attendance for student ID: {} on date: {}", dto.getStudentId(), dto.getDate());

        Student student = studentRepository.findById(dto.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        // Prevent duplicate entry for same student + date
        if (attendanceRepository.findByStudentIdAndDate(dto.getStudentId(), dto.getDate()).isPresent()) {
            throw new IllegalArgumentException("Attendance already marked for this student on " + dto.getDate());
        }

        Attendance attendance = Attendance.builder()
            .student(student)
            .date(dto.getDate())
            .status(dto.getStatus())
            .remarks(dto.getRemarks())
            .build();

        return attendanceRepository.save(attendance);
    }

    /**
     * Update an existing attendance record.
     */
    public Attendance updateAttendance(Long id, AttendanceDTO dto) {
        logger.info("Updating attendance ID: {}", id);
        Attendance existing = attendanceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with ID: " + id));

        existing.setStatus(dto.getStatus());
        existing.setRemarks(dto.getRemarks());
        return attendanceRepository.save(existing);
    }

    /**
     * Get all attendance records for a specific student.
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByStudent(Long studentId) {
        return attendanceRepository.findByStudentIdOrderByDateDesc(studentId);
    }

    /**
     * Get all attendance records (admin view).
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAllByOrderByDateDesc();
    }

    /**
     * Get attendance for a specific date.
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDateOrderByStudentNameAsc(date);
    }

    /**
     * Calculate attendance percentage for a student.
     * @param studentId student ID
     * @return percentage (0.0 – 100.0)
     */
    @Transactional(readOnly = true)
    public double calculateAttendancePercentage(Long studentId) {
        long total = attendanceRepository.countByStudentId(studentId);
        if (total == 0) return 0.0;
        long present = attendanceRepository.countPresentByStudentId(studentId);
        return Math.round((double) present / total * 10000.0) / 100.0;
    }

    /**
     * Delete an attendance record.
     */
    public void deleteAttendance(Long id) {
        logger.warn("Deleting attendance ID: {}", id);
        Attendance att = attendanceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with ID: " + id));
        attendanceRepository.delete(att);
    }

    /**
     * Get attendance in a date range for a student.
     */
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceInRange(Long studentId, LocalDate start, LocalDate end) {
        return attendanceRepository.findByStudentIdAndDateRange(studentId, start, end);
    }

    /**
     * Map DTO to entity.
     */
    public AttendanceDTO mapToDTO(Attendance a) {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setAttendanceId(a.getAttendanceId());
        dto.setStudentId(a.getStudent().getId());
        dto.setStudentName(a.getStudent().getName());
        dto.setDate(a.getDate());
        dto.setStatus(a.getStatus());
        dto.setRemarks(a.getRemarks());
        return dto;
    }
}
