package com.sms.service;

import com.sms.dto.DashboardStatsDTO;
import com.sms.entity.Attendance.AttendanceStatus;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.MarksRepository;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Service for aggregating dashboard statistics for admin panel.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;

    /**
     * Collect and return all dashboard statistics.
     */
    @Transactional(readOnly = true)
    public DashboardStatsDTO getDashboardStats() {
        long totalStudents = studentRepository.count();
        long activeStudents = studentRepository.countByIsActiveTrue();
        long totalAttendance = attendanceRepository.count();
        long totalMarks = marksRepository.count();

        // Today's attendance
        LocalDate today = LocalDate.now();
        long presentToday = attendanceRepository.findByDateOrderByStudentNameAsc(today)
            .stream()
            .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
            .count();
        long absentToday = attendanceRepository.findByDateOrderByStudentNameAsc(today)
            .stream()
            .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
            .count();

        return DashboardStatsDTO.builder()
            .totalStudents(totalStudents)
            .activeStudents(activeStudents)
            .totalAttendanceRecords(totalAttendance)
            .totalMarksRecords(totalMarks)
            .presentToday(presentToday)
            .absentToday(absentToday)
            .build();
    }
}
