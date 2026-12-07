package com.sandev.virtualbookstoreapp.auth.controller;

import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.request.RegistrationRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import com.sandev.virtualbookstoreapp.auth.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    // --- API ENDPOINTS (JSON) ---

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest authenticationRequest) {
        return new ResponseEntity<>(this.authenticationService.login(authenticationRequest), HttpStatus.OK);
    }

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

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registrationRequest") RegistrationRequest registrationRequest,
            BindingResult bindingResult,
            Model model) {

        // 1. If validation fails (e.g., passwords don't match, invalid email), stay on the page
        if (bindingResult.hasErrors()) {
            return "user/register";
        }

        try {
            // 2. Call your service to save the user
            this.authenticationService.register(registrationRequest);
        } catch (Exception e) {
            // 3. Catch exceptions (like "Email already exists")
            model.addAttribute("error", e.getMessage());
            return "user/register";
        }

        // 4. On success, redirect to the login page
        return "redirect:/auth/login?success";
    }
}