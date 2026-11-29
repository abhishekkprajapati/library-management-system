package com.example.librarymanagement.controller;

import com.example.librarymanagement.entity.Issue;
import com.example.librarymanagement.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/issue")
public class IssueController {

    private final LibraryService libraryService;

    public IssueController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping
    public String issueHome() {
        return "redirect:/issue/list";
    }

    @GetMapping("/new")
    public String issuePage(Model model) {
        model.addAttribute("issue", new Issue());
        return "issue";
    }

    @PostMapping("/save")
    public String saveIssue(@ModelAttribute Issue issue, Model model) {
        try {
            this.libraryService.issueBook(issue);
            return "redirect:/issue/list";
        } catch (IllegalStateException | IllegalArgumentException e) {
            model.addAttribute("issue", issue);
            model.addAttribute("error", e.getMessage());
            return "issue";
        }
    }

    @GetMapping("/list")
    public String listIssues(Model model) {
        model.addAttribute("issues", this.libraryService.getAllIssues());
        return "issues";
    }

    @PostMapping("/return/{id}")
    public String returnBook(@PathVariable Integer id, Model model) {
        try {
            this.libraryService.returnBook(id);
            return "redirect:/issue/list";
        } catch (IllegalStateException | IllegalArgumentException e) {
            model.addAttribute("issues", this.libraryService.getAllIssues());
            model.addAttribute("error", e.getMessage());
            return "issues";
        }
    }
}