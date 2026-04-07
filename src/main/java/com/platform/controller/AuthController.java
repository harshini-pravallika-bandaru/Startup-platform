package com.platform.controller;

import com.platform.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) model.addAttribute("error", "Invalid email or password.");
        if (logout != null) model.addAttribute("message", "You have been logged out.");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("userType", "startup");
        return "auth/register";
    }

    @PostMapping("/register/startup")
    public String registerStartup(@RequestParam String email,
                                  @RequestParam String contactInfo,
                                  @RequestParam String password,
                                  @RequestParam String confirmPassword,
                                  RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match.");
            return "redirect:/auth/register?type=startup";
        }
        try {
            authService.registerStartup(email, contactInfo, password);
            redirectAttributes.addFlashAttribute("message",
                    "Registration successful! Please log in.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/register?type=startup";
        }
    }

    @PostMapping("/register/investor")
    public String registerInvestor(@RequestParam String email,
                                   @RequestParam String contactInfo,
                                   @RequestParam String password,
                                   @RequestParam String confirmPassword,
                                   @RequestParam String investorName,
                                   RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match.");
            return "redirect:/auth/register?type=investor";
        }
        try {
            authService.registerInvestor(email, contactInfo, password, investorName);
            redirectAttributes.addFlashAttribute("message",
                    "Registration successful! Please log in.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/register?type=investor";
        }
    }
}