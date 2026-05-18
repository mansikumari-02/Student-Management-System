package com.sms.controller;

import com.sms.dto.AttendanceDTO;
import com.sms.entity.Attendance;
import com.sms.entity.Attendance.AttendanceStatus;
import com.sms.service.AttendanceService;
import com.sms.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller handling Attendance operations via Thymeleaf views.
 */
@Controller
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;

    // ============================================================
    // LIST ALL ATTENDANCE
    // ============================================================

    @GetMapping
    public String listAttendance(Model model) {
        List<Attendance> records = attendanceService.getAllAttendance();
        model.addAttribute("attendanceList", records);
        model.addAttribute("activePage", "attendance");
        return "attendance/list";
    }

    // ============================================================
    // MARK ATTENDANCE FORM
    // ============================================================

    @GetMapping("/mark")
    public String showMarkForm(Model model) {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setDate(LocalDate.now());
        model.addAttribute("attendanceDTO", dto);
        model.addAttribute("students", studentService.getAllActiveStudents());
        model.addAttribute("statuses", AttendanceStatus.values());
        model.addAttribute("activePage", "attendance");
        return "attendance/form";
    }

    @PostMapping("/mark")
    public String markAttendance(
            @Valid @ModelAttribute("attendanceDTO") AttendanceDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            model.addAttribute("students", studentService.getAllActiveStudents());
            model.addAttribute("statuses", AttendanceStatus.values());
            model.addAttribute("activePage", "attendance");
            return "attendance/form";
        }

        try {
            attendanceService.markAttendance(dto);
            redirectAttrs.addFlashAttribute("successMessage", "Attendance marked successfully!");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("students", studentService.getAllActiveStudents());
            model.addAttribute("statuses", AttendanceStatus.values());
            model.addAttribute("activePage", "attendance");
            return "attendance/form";
        }

        return "redirect:/attendance";
    }

    // ============================================================
    // EDIT ATTENDANCE
    // ============================================================

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Attendance att = attendanceService.getAttendanceByStudent(id).isEmpty()
            ? null
            : null; // handled by getAttendanceByStudent returning list

        // Load attendance directly
        AttendanceDTO dto = attendanceService.mapToDTO(
            attendanceService.getAttendanceByStudent(id).stream()
                .filter(a -> a.getAttendanceId().equals(id))
                .findFirst()
                .orElseThrow()
        );

        model.addAttribute("attendanceDTO", dto);
        model.addAttribute("students", studentService.getAllActiveStudents());
        model.addAttribute("statuses", AttendanceStatus.values());
        model.addAttribute("activePage", "attendance");
        return "attendance/form";
    }

    @PostMapping("/{id}/edit")
    public String updateAttendance(
            @PathVariable Long id,
            @Valid @ModelAttribute("attendanceDTO") AttendanceDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            model.addAttribute("students", studentService.getAllActiveStudents());
            model.addAttribute("statuses", AttendanceStatus.values());
            model.addAttribute("activePage", "attendance");
            return "attendance/form";
        }

        attendanceService.updateAttendance(id, dto);
        redirectAttrs.addFlashAttribute("successMessage", "Attendance updated successfully!");
        return "redirect:/attendance";
    }

    // ============================================================
    // VIEW STUDENT ATTENDANCE
    // ============================================================

    @GetMapping("/student/{studentId}")
    public String viewStudentAttendance(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getStudentById(studentId));
        model.addAttribute("attendanceList", attendanceService.getAttendanceByStudent(studentId));
        model.addAttribute("percentage", attendanceService.calculateAttendancePercentage(studentId));
        model.addAttribute("activePage", "attendance");
        return "attendance/student-attendance";
    }

    // ============================================================
    // DELETE
    // ============================================================

    @PostMapping("/{id}/delete")
    public String deleteAttendance(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        attendanceService.deleteAttendance(id);
        redirectAttrs.addFlashAttribute("successMessage", "Attendance record deleted.");
        return "redirect:/attendance";
    }
}
