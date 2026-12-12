package com.sandev.virtualbookstoreapp.auth.impl;


import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.request.RefreshRequest;
import com.sandev.virtualbookstoreapp.auth.dto.request.RegistrationRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import com.sandev.virtualbookstoreapp.auth.service.AuthenticationService;
import com.sandev.virtualbookstoreapp.exception.BusinessException;
import com.sandev.virtualbookstoreapp.role.entity.Role;
import com.sandev.virtualbookstoreapp.role.repository.RoleRepository;
import com.sandev.virtualbookstoreapp.security.JwtService;
import com.sandev.virtualbookstoreapp.user.entity.User;
import com.sandev.virtualbookstoreapp.user.mapper.UserMapper;
import com.sandev.virtualbookstoreapp.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.sandev.virtualbookstoreapp.exception.ErrorCode.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    public AuthenticationResponse login(final LoginRequest request) {
        log.info("Login request for email: {}", request.getEmail());
        final Authentication authentication = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        final User user = (User) authentication.getPrincipal();
        return generateTokens(user);
    }

    @Override
    @Transactional
    public void register(final RegistrationRequest request) {
        log.info("Register request for email: {}", request.getEmail());
        checkEmailExists(request.getEmail());
        checkPhoneNumberExists(request.getPhoneNumber());
        checkPasswordMatch(request.getPassword(), request.getConfirmPassword());
        final Role role = this.roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new EntityNotFoundException("Role user is not found "));
        final List<Role> roles = new ArrayList<>();
        roles.add(role);

        final User user = this.userMapper.toUser(request);
        user.setRoleList(roles);

        log.info("User {} has been registered", user.getUsername());
        this.userRepository.save(user);

//        emailOutboxService.queueVerificationEmail(user, buildVerificationLink(user));
    }


    @Override
    public AuthenticationResponse refreshToken(final RefreshRequest request) {
        final String newAccessToken = this.jwtService.generateRefreshAccessToken(request.getRefreshToken());
        final String tokenType = "Bearer";

        return AuthenticationResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType(tokenType)
                .build();
    }

    @Override
    public AuthenticationResponse generateTokens(final User user) {
        final String accessToken = this.jwtService.generateAccessToken(user.getUsername());
        final String refreshToken = this.jwtService.generateRefreshToken(user.getUsername());
        final String tokenType = "Bearer";

        return AuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(tokenType)
                .build();
    }

    private void checkPhoneNumberExists(final String phoneNumber) {
        final boolean phoneNumberExists = this.userRepository.existsByPhoneNumber(phoneNumber);
        if (phoneNumberExists) {
            throw new BusinessException(PHONE_NUMBER_ALREADY_EXISTS);
        }
    }

    private void checkPasswordMatch(final String password, final String confirmPassword) {
        final boolean passwordMatch = password.equals(confirmPassword);
        final boolean isPasswordBlank = password.isBlank();
        if (!passwordMatch || isPasswordBlank) {
            throw new BusinessException(REGISTER_PASSWORD_MISMATCH);
        }
    }

    private void checkEmailExists(final String email) {
        final boolean emailExists = this.userRepository.findByEmailIgnoreCase(email).isPresent();
        if (emailExists) {
            throw new BusinessException(EMAIL_ALREADY_EXISTS);
        }
    }
}
