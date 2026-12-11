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
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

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
    @ResponseBody
    public ResponseEntity<Void> registerUser(@Valid @RequestBody RegistrationRequest registrationRequest) {
        try {
            this.authenticationService.register(registrationRequest);
            return new ResponseEntity<>(HttpStatus.CREATED);

        } catch (Exception e) {
            // 3. On failure (e.g., Email already exists), return 400 Bad Request
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}