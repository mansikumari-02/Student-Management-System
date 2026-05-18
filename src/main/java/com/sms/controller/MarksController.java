package com.sms.controller;

import com.sms.dto.MarksDTO;
import com.sms.entity.Marks;
import com.sms.service.MarksService;
import com.sms.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller handling Marks operations via Thymeleaf views.
 */
@Controller
@RequestMapping("/marks")
@RequiredArgsConstructor
public class MarksController {

    private final MarksService marksService;
    private final StudentService studentService;

    private static final List<String> SUBJECTS = List.of(
        "Mathematics", "Physics", "Chemistry", "Biology",
        "Computer Science", "English", "History", "Geography"
    );

    private static final List<String> EXAM_TYPES = List.of(
        "Mid-Term", "Final", "Unit Test", "Assignment", "Practical"
    );

    // ============================================================
    // LIST ALL MARKS
    // ============================================================

    @GetMapping
    public String listMarks(Model model) {
        model.addAttribute("marksList", marksService.getAllMarks());
        model.addAttribute("activePage", "marks");
        return "marks/list";
    }

    // ============================================================
    // ADD MARKS
    // ============================================================

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("marksDTO", new MarksDTO());
        model.addAttribute("students", studentService.getAllActiveStudents());
        model.addAttribute("subjects", SUBJECTS);
        model.addAttribute("examTypes", EXAM_TYPES);
        model.addAttribute("activePage", "marks");
        return "marks/form";
    }

    @PostMapping("/add")
    public String addMarks(
            @Valid @ModelAttribute("marksDTO") MarksDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            model.addAttribute("students", studentService.getAllActiveStudents());
            model.addAttribute("subjects", SUBJECTS);
            model.addAttribute("examTypes", EXAM_TYPES);
            model.addAttribute("activePage", "marks");
            return "marks/form";
        }

        marksService.addMarks(dto);
        redirectAttrs.addFlashAttribute("successMessage", "Marks added successfully!");
        return "redirect:/marks";
    }

    // ============================================================
    // EDIT MARKS
    // ============================================================

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Marks marks = marksService.getMarksById(id);
        MarksDTO dto = marksService.mapToDTO(marks);
        model.addAttribute("marksDTO", dto);
        model.addAttribute("students", studentService.getAllActiveStudents());
        model.addAttribute("subjects", SUBJECTS);
        model.addAttribute("examTypes", EXAM_TYPES);
        model.addAttribute("activePage", "marks");
        return "marks/form";
    }

    @PostMapping("/{id}/edit")
    public String updateMarks(
            @PathVariable Long id,
            @Valid @ModelAttribute("marksDTO") MarksDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            model.addAttribute("students", studentService.getAllActiveStudents());
            model.addAttribute("subjects", SUBJECTS);
            model.addAttribute("examTypes", EXAM_TYPES);
            model.addAttribute("activePage", "marks");
            return "marks/form";
        }

        marksService.updateMarks(id, dto);
        redirectAttrs.addFlashAttribute("successMessage", "Marks updated successfully!");
        return "redirect:/marks";
    }

    // ============================================================
    // RESULT REPORT FOR A STUDENT
    // ============================================================

    @GetMapping("/report/{studentId}")
    public String viewResultReport(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getStudentById(studentId));
        model.addAttribute("marksList", marksService.getMarksByStudent(studentId));
        model.addAttribute("totalObtained", marksService.getTotalMarksObtained(studentId));
        model.addAttribute("totalMax", marksService.getTotalMaxMarks(studentId));
        model.addAttribute("overallPercentage", marksService.calculateOverallPercentage(studentId));
        model.addAttribute("activePage", "marks");
        return "marks/report";
    }

    // ============================================================
    // DELETE
    // ============================================================

    @PostMapping("/{id}/delete")
    public String deleteMarks(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        marksService.deleteMarks(id);
        redirectAttrs.addFlashAttribute("successMessage", "Marks record deleted.");
        return "redirect:/marks";
    }
}
