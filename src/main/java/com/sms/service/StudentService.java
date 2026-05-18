package com.sms.service;

import com.sms.dto.StudentDTO;
import com.sms.entity.Student;
import com.sms.exception.ResourceNotFoundException;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for Student business logic.
 * Handles CRUD operations and student management.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    // ============================================================
    // CREATE
    // ============================================================

    /**
     * Add a new student to the system.
     * @param dto student data
     * @return saved student entity
     */
    public Student addStudent(StudentDTO dto) {
        logger.info("Adding new student: {}", dto.getName());

        // Check for duplicate email
        if (studentRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("A student with email '" + dto.getEmail() + "' already exists.");
        }

        Student student = mapToEntity(dto);
        Student saved = studentRepository.save(student);
        logger.info("Student added with ID: {}", saved.getId());
        return saved;
    }

    // ============================================================
    // READ
    // ============================================================

    /**
     * Get all students (paged).
     */
    @Transactional(readOnly = true)
    public Page<Student> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable);
    }

    /**
     * Get all active students.
     */
    @Transactional(readOnly = true)
    public List<Student> getAllActiveStudents() {
        return studentRepository.findByIsActiveTrue();
    }

    /**
     * Get student by ID.
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
    }

    /**
     * Search students by keyword (name, email, or course).
     */
    @Transactional(readOnly = true)
    public Page<Student> searchStudents(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return studentRepository.findAll(pageable);
        }
        return studentRepository.searchByKeyword(keyword.trim(), pageable);
    }

    /**
     * Get distinct courses.
     */
    @Transactional(readOnly = true)
    public List<String> getDistinctCourses() {
        return studentRepository.findDistinctCourses();
    }

    /**
     * Total student count.
     */
    @Transactional(readOnly = true)
    public long countStudents() {
        return studentRepository.count();
    }

    // ============================================================
    // UPDATE
    // ============================================================

    /**
     * Update an existing student.
     * @param id   student ID
     * @param dto  updated data
     * @return updated student entity
     */
    public Student updateStudent(Long id, StudentDTO dto) {
        logger.info("Updating student ID: {}", id);
        Student existing = getStudentById(id);

        // If email changed, check for conflicts
        if (!existing.getEmail().equalsIgnoreCase(dto.getEmail())) {
            if (studentRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Email '" + dto.getEmail() + "' is already in use.");
            }
        }

        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setCourse(dto.getCourse());
        existing.setPhone(dto.getPhone());
        existing.setAddress(dto.getAddress());

        Student updated = studentRepository.save(existing);
        logger.info("Student ID {} updated successfully.", id);
        return updated;
    }

    // ============================================================
    // DELETE
    // ============================================================

    /**
     * Soft-delete a student by marking them inactive.
     * @param id student ID
     */
    public void deleteStudent(Long id) {
        logger.info("Deleting student ID: {}", id);
        Student student = getStudentById(id);
        student.setIsActive(false);
        studentRepository.save(student);
        logger.info("Student ID {} marked inactive.", id);
    }

    /**
     * Hard-delete a student permanently.
     * @param id student ID
     */
    public void hardDeleteStudent(Long id) {
        logger.warn("Hard deleting student ID: {}", id);
        Student student = getStudentById(id);
        studentRepository.delete(student);
    }

    // ============================================================
    // MAPPER
    // ============================================================

    /**
     * Map StudentDTO to Student entity.
     */
    public Student mapToEntity(StudentDTO dto) {
        return Student.builder()
            .id(dto.getId())
            .name(dto.getName())
            .email(dto.getEmail())
            .course(dto.getCourse())
            .phone(dto.getPhone())
            .address(dto.getAddress())
            .isActive(true)
            .build();
    }

    /**
     * Map Student entity to StudentDTO.
     */
    public StudentDTO mapToDTO(Student student) {
        return StudentDTO.builder()
            .id(student.getId())
            .name(student.getName())
            .email(student.getEmail())
            .course(student.getCourse())
            .phone(student.getPhone())
            .address(student.getAddress())
            .build();
    }
}
