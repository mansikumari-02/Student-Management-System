package com.sms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Entity representing student Marks for subjects.
 * Maps to the 'marks' table in the SQLite database.
 */
@Entity
@Table(name = "marks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "marks_id")
    private Long marksId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @NotNull(message = "Student is required")
    private Student student;

    @NotBlank(message = "Subject is required")
    @Size(max = 100, message = "Subject name too long")
    @Column(nullable = false, length = 100)
    private String subject;

    @NotNull(message = "Marks obtained are required")
    @Min(value = 0, message = "Marks cannot be negative")
    @Max(value = 100, message = "Marks cannot exceed 100")
    @Column(name = "marks_obtained", nullable = false)
    private Integer marksObtained;

    @NotNull(message = "Total marks are required")
    @Min(value = 1, message = "Total marks must be at least 1")
    @Max(value = 100, message = "Total marks cannot exceed 100")
    @Column(name = "total_marks", nullable = false)
    @Builder.Default
    private Integer totalMarks = 100;

    @Column(name = "exam_type", length = 50)
    @Builder.Default
    private String examType = "Mid-Term";

    /**
     * Calculates the percentage for this subject.
     * @return percentage as double
     */
    public double getPercentage() {
        if (totalMarks == 0) return 0;
        return (double) marksObtained / totalMarks * 100;
    }

    /**
     * Returns grade letter based on percentage.
     * @return grade string
     */
    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 50) return "D";
        return "F";
    }
}
