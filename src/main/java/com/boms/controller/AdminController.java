package com.boms.controller;

import com.boms.entity.User;
import com.boms.service.ContactInquiryService;
import com.boms.service.ProposalService;
import com.boms.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    private final UserService userService;
    private final ContactInquiryService inquiryService;
    private final ProposalService proposalService;
    
    public AdminController(UserService userService, ContactInquiryService inquiryService, ProposalService proposalService) {
        this.userService = userService;
        this.inquiryService = inquiryService;
        this.proposalService = proposalService;
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalInquiries", inquiryService.getAllInquiries().size());
        model.addAttribute("totalProposals", proposalService.getAllProposals().size());
        model.addAttribute("inquiries", inquiryService.getAllInquiries());
        model.addAttribute("proposals", proposalService.getAllProposals());
        return "admin/dashboard";
    }
    
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("newUser", new User());
        return "admin/users";
    }
    
    @PostMapping("/users")
    public String createUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            userService.createUser(user);
            redirectAttributes.addFlashAttribute("success", "User created successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.findById(id).orElse(null);
        if (user != null) {
            user.setEnabled(!user.isEnabled());
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("success", "User status updated.");
        }
        return "redirect:/admin/users";
    }
}