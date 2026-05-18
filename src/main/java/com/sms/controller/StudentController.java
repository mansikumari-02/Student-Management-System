package com.sms.controller;

import com.sms.dto.StudentDTO;
import com.sms.entity.Student;
import com.sms.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller handling Student CRUD operations via Thymeleaf views.
 */
@Controller
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    // ============================================================
    // LIST / SEARCH
    // ============================================================

    /**
     * Show all students with pagination and optional keyword search.
     */
    @GetMapping
    public String listStudents(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Student> studentPage = studentService.searchStudents(keyword, pageable);

        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", studentPage.getTotalPages());
        model.addAttribute("totalItems", studentPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);
        model.addAttribute("activePage", "students");
        return "students/list";
    }

    // ============================================================
    // VIEW SINGLE STUDENT
    // ============================================================

    @GetMapping("/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("activePage", "students");
        return "students/view";
    }

    // ============================================================
    // CREATE
    // ============================================================

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("studentDTO", new StudentDTO());
        model.addAttribute("activePage", "students");
        model.addAttribute("formTitle", "Add New Student");
        return "students/form";
    }

    @PostMapping("/new")
    public String addStudent(
            @Valid @ModelAttribute("studentDTO") StudentDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            model.addAttribute("activePage", "students");
            model.addAttribute("formTitle", "Add New Student");
            return "students/form";
        }

        try {
            studentService.addStudent(dto);
            redirectAttrs.addFlashAttribute("successMessage", "Student added successfully!");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("activePage", "students");
            model.addAttribute("formTitle", "Add New Student");
            return "students/form";
        }

        return "redirect:/students";
    }

    // ============================================================
    // EDIT
    // ============================================================

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        StudentDTO dto = studentService.mapToDTO(student);
        model.addAttribute("studentDTO", dto);
        model.addAttribute("activePage", "students");
        model.addAttribute("formTitle", "Edit Student");
        return "students/form";
    }

    @PostMapping("/{id}/edit")
    public String updateStudent(
            @PathVariable Long id,
            @Valid @ModelAttribute("studentDTO") StudentDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            model.addAttribute("activePage", "students");
            model.addAttribute("formTitle", "Edit Student");
            return "students/form";
        }

        try {
            studentService.updateStudent(id, dto);
            redirectAttrs.addFlashAttribute("successMessage", "Student updated successfully!");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("activePage", "students");
            model.addAttribute("formTitle", "Edit Student");
            return "students/form";
        }

        return "redirect:/students";
    }

    // ============================================================
    // DELETE
    // ============================================================

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        studentService.deleteStudent(id);
        redirectAttrs.addFlashAttribute("successMessage", "Student removed successfully.");
        return "redirect:/students";
    }
}
