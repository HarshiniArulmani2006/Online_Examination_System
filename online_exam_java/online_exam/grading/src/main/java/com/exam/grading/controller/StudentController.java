package com.exam.grading.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.exam.grading.entity.User;
import com.exam.grading.service.ExamService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student")
public class StudentController {
    
    @Autowired 
    private ExamService examService;

    private User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        
        var exams = examService.getActiveExams();
        model.addAttribute("user", user);
        model.addAttribute("exams", exams);
        return "student/dashboard";
    }

    @GetMapping("/exams")
    public String viewExams(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        
        var exams = examService.getActiveExams();
        model.addAttribute("exams", exams);
        model.addAttribute("user", user);
        return "student/exams";
    }

    @GetMapping("/exam/{id}")
    public String takeExam(@PathVariable Long id, HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        
        var examOpt = examService.getExamById(id);
        if (examOpt.isEmpty()) return "redirect:/student/dashboard";
        
        model.addAttribute("exam", examOpt.get());
        model.addAttribute("user", user);
        return "student/exam";
    }

    @PostMapping("/exam/{id}/submit")
    public String submitExam(@PathVariable Long id, HttpSession session) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        
        return "redirect:/student/results?success";
    }

    @GetMapping("/results")
    public String viewResults(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";
        
        model.addAttribute("user", user);
        return "student/results";
    }
}