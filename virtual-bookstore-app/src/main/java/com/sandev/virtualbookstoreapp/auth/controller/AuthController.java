package com.sandev.virtualbookstoreapp.auth.controller;

import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.request.RegistrationRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import com.sandev.virtualbookstoreapp.auth.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest authenticationRequest) {
        return new ResponseEntity<>(this.authenticationService.login(authenticationRequest), HttpStatus.OK);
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

    @GetMapping("/me")
    public ResponseEntity<Map<String,String>> getCurrentUser(Authentication authentication) {
        return ResponseEntity.ok(Map.of("name", authentication.getName()));
    }
}