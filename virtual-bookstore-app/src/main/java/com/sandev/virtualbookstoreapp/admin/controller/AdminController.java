package com.sandev.virtualbookstoreapp.admin.controller;

import com.sandev.virtualbookstoreapp.admin.service.AdminService;
import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest authenticationRequest) {
        return new ResponseEntity<>(this.adminService.adminLogin(authenticationRequest), HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<String> me() {
        return ResponseEntity.ok("Dash Board: !me");
    }

    @GetMapping("/login-page")
    public String showAdminLoginPage() {
        return "admin/login";
    }

    // 4. The endpoint that serves the page AFTER login
    @GetMapping("/dashboard")
    public String showAdminDashboard() {
        return "admin/dashboard";
    }
}
