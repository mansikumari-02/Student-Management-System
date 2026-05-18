package com.sms;

import com.sms.entity.Student;
import com.sms.repository.StudentRepository;
import com.sms.service.StudentService;
import com.sms.dto.StudentDTO;
import com.sms.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for the Student Management System.
 * Uses an in-memory SQLite database for isolation.
 */
@SpringBootTest
@Transactional
class StudentManagementSystemApplicationTests {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    private StudentDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleDTO = StudentDTO.builder()
            .name("John Doe")
            .email("john.doe@test.com")
            .course("B.Tech Computer Science")
            .phone("9876543210")
            .address("123 Test Street")
            .build();
    }

    @Test
    void contextLoads() {
        // Verify application context loads without errors
        assertThat(studentService).isNotNull();
    }

    @Test
    void shouldAddStudent() {
        Student saved = studentService.addStudent(sampleDTO);
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isPositive();
        assertThat(saved.getName()).isEqualTo("John Doe");
        assertThat(saved.getEmail()).isEqualTo("john.doe@test.com");
    }

    @Test
    void shouldGetStudentById() {
        Student saved = studentService.addStudent(sampleDTO);
        Student found = studentService.getStudentById(saved.getId());
        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getName()).isEqualTo("John Doe");
    }

    @Test
    void shouldThrowWhenStudentNotFound() {
        assertThatThrownBy(() -> studentService.getStudentById(9999L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("9999");
    }

    @Test
    void shouldUpdateStudent() {
        Student saved = studentService.addStudent(sampleDTO);
        sampleDTO.setName("Jane Doe");
        sampleDTO.setPhone("9123456789");
        Student updated = studentService.updateStudent(saved.getId(), sampleDTO);
        assertThat(updated.getName()).isEqualTo("Jane Doe");
        assertThat(updated.getPhone()).isEqualTo("9123456789");
    }

    @Test
    void shouldSoftDeleteStudent() {
        Student saved = studentService.addStudent(sampleDTO);
        studentService.deleteStudent(saved.getId());
        Student deleted = studentService.getStudentById(saved.getId());
        assertThat(deleted.getIsActive()).isFalse();
    }

    @Test
    void shouldRejectDuplicateEmail() {
        studentService.addStudent(sampleDTO);

        StudentDTO duplicate = StudentDTO.builder()
            .name("Another Person")
            .email("john.doe@test.com") // same email
            .course("BCA")
            .phone("9000000001")
            .build();

        assertThatThrownBy(() -> studentService.addStudent(duplicate))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCountStudents() {
        long before = studentService.countStudents();
        studentService.addStudent(sampleDTO);
        assertThat(studentService.countStudents()).isEqualTo(before + 1);
    }
}
