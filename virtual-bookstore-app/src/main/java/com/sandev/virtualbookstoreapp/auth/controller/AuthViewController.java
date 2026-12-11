package com.sandev.virtualbookstoreapp.auth.controller;

import com.sandev.virtualbookstoreapp.auth.dto.request.RegistrationRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class AuthViewController {
    // --- WEB ENDPOINTS (HTML / Thymeleaf) ---

    @GetMapping("/login")
    public String showUserLoginPage() {
        return "user/login";
    }

    @GetMapping("/register")
    public String showUserRegisterPage(Model model) {
        // Pass a new empty DTO to the template so Thymeleaf doesn't crash
        model.addAttribute("registrationRequest", new RegistrationRequest());
        return "user/register";
    }
}
