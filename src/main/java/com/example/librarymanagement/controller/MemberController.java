package com.example.librarymanagement.controller;

import com.example.librarymanagement.entity.Member;
import com.example.librarymanagement.repository.MemberRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MemberController {

    private final MemberRepository memberRepository;

    public MemberController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @GetMapping("/members")
    public String members(Model model) {
        model.addAttribute("members", this.memberRepository.findAll());
        return "members";
    }

    @GetMapping("/members/add")
    public String addMemberPage(Model model) {
        model.addAttribute("member", new Member());
        return "add-member";
    }

    @PostMapping("/members/save")
    public String saveMember(@ModelAttribute Member member) {
        this.memberRepository.save(member);
        return "redirect:/members";
    }

    @GetMapping("/members/edit/{id}")
    public String editMember(@PathVariable Integer id, Model model) {
        Member member = this.memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found"));
        model.addAttribute("member", member);
        return "edit-member";
    }

    @PostMapping("/members/update")
    public String updateMember(@ModelAttribute Member member) {
        this.memberRepository.save(member);
        return "redirect:/members";
    }

    @GetMapping("/members/delete/{id}")
    public String deleteMember(@PathVariable Integer id) {
        this.memberRepository.deleteById(id);
        return "redirect:/members";
    }
}