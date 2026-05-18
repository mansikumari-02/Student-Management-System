package com.sms.service;

import com.sms.dto.MarksDTO;
import com.sms.entity.Marks;
import com.sms.entity.Student;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.MarksRepository;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for Marks business logic.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MarksService {

    private static final Logger logger = LoggerFactory.getLogger(MarksService.class);

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;

    /**
     * Add marks for a student in a subject.
     */
    public Marks addMarks(MarksDTO dto) {
        logger.info("Adding marks for student ID: {}, subject: {}", dto.getStudentId(), dto.getSubject());

        Student student = studentRepository.findById(dto.getStudentId())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudentId()));

        Marks marks = Marks.builder()
            .student(student)
            .subject(dto.getSubject())
            .marksObtained(dto.getMarksObtained())
            .totalMarks(dto.getTotalMarks() != null ? dto.getTotalMarks() : 100)
            .examType(dto.getExamType() != null ? dto.getExamType() : "Mid-Term")
            .build();

        return marksRepository.save(marks);
    }

    /**
     * Update existing marks.
     */
    public Marks updateMarks(Long id, MarksDTO dto) {
        logger.info("Updating marks ID: {}", id);
        Marks existing = marksRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Marks not found with ID: " + id));

        existing.setSubject(dto.getSubject());
        existing.setMarksObtained(dto.getMarksObtained());
        existing.setTotalMarks(dto.getTotalMarks());
        existing.setExamType(dto.getExamType());
        return marksRepository.save(existing);
    }

    /**
     * Get marks by ID.
     */
    @Transactional(readOnly = true)
    public Marks getMarksById(Long id) {
        return marksRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Marks not found with ID: " + id));
    }

    /**
     * Get all marks for a student.
     */
    @Transactional(readOnly = true)
    public List<Marks> getMarksByStudent(Long studentId) {
        return marksRepository.findByStudentId(studentId);
    }

    /**
     * Get all marks records.
     */
    @Transactional(readOnly = true)
    public List<Marks> getAllMarks() {
        return marksRepository.findAll();
    }

    /**
     * Calculate total marks obtained by a student.
     */
    @Transactional(readOnly = true)
    public int getTotalMarksObtained(Long studentId) {
        Integer total = marksRepository.sumMarksObtainedByStudentId(studentId);
        return total != null ? total : 0;
    }

    /**
     * Calculate total maximum marks for a student.
     */
    @Transactional(readOnly = true)
    public int getTotalMaxMarks(Long studentId) {
        Integer total = marksRepository.sumTotalMarksByStudentId(studentId);
        return total != null ? total : 0;
    }

    /**
     * Calculate overall percentage for a student.
     */
    @Transactional(readOnly = true)
    public double calculateOverallPercentage(Long studentId) {
        int obtained = getTotalMarksObtained(studentId);
        int total = getTotalMaxMarks(studentId);
        if (total == 0) return 0.0;
        return Math.round((double) obtained / total * 10000.0) / 100.0;
    }

    /**
     * Delete marks record.
     */
    public void deleteMarks(Long id) {
        logger.warn("Deleting marks ID: {}", id);
        Marks marks = marksRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Marks not found with ID: " + id));
        marksRepository.delete(marks);
    }

    /**
     * Get distinct subjects.
     */
    @Transactional(readOnly = true)
    public List<String> getDistinctSubjects() {
        return marksRepository.findDistinctSubjects();
    }

    /**
     * Map entity to DTO.
     */
    public MarksDTO mapToDTO(Marks m) {
        MarksDTO dto = new MarksDTO();
        dto.setMarksId(m.getMarksId());
        dto.setStudentId(m.getStudent().getId());
        dto.setStudentName(m.getStudent().getName());
        dto.setSubject(m.getSubject());
        dto.setMarksObtained(m.getMarksObtained());
        dto.setTotalMarks(m.getTotalMarks());
        dto.setExamType(m.getExamType());
        return dto;
    }
}
