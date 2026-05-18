package com.sms.dto;

import lombok.*;

/**
 * DTO carrying dashboard statistics for the admin panel.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {

    private long totalStudents;
    private long activeStudents;
    private long totalAttendanceRecords;
    private long totalMarksRecords;
    private double averageAttendancePercentage;
    private double averageMarksPercentage;
    private long presentToday;
    private long absentToday;
}
