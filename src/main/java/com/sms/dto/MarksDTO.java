package com.sms.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for Marks create/update.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarksDTO {

    private Long marksId;

    @NotNull(message = "Student is required")
    private Long studentId;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotNull(message = "Marks obtained are required")
    @Min(value = 0, message = "Marks cannot be negative")
    @Max(value = 100, message = "Marks cannot exceed 100")
    private Integer marksObtained;

    @NotNull(message = "Total marks are required")
    @Min(value = 1, message = "Total must be at least 1")
    private Integer totalMarks;

    private String examType;

    // Student name for display
    private String studentName;
}
