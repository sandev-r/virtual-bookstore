package com.sandev.virtualbookstoreapp.auth.service;


import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.request.RefreshRequest;
import com.sandev.virtualbookstoreapp.auth.dto.request.RegistrationRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import com.sandev.virtualbookstoreapp.user.entity.User;

public interface AuthenticationService {
    AuthenticationResponse login(LoginRequest request);
    AuthenticationResponse generateTokens(User user);
    void register(RegistrationRequest request);
    AuthenticationResponse refreshToken(RefreshRequest request);
}
