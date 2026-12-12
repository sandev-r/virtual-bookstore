package com.sandev.virtualbookstoreapp.admin.impl;

import com.sandev.virtualbookstoreapp.admin.service.AdminService;
import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import com.sandev.virtualbookstoreapp.auth.service.AuthenticationService;
import com.sandev.virtualbookstoreapp.exception.BusinessException;
import com.sandev.virtualbookstoreapp.user.entity.User;
import com.sandev.virtualbookstoreapp.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import static com.sandev.virtualbookstoreapp.exception.ErrorCode.ACCESS_DENIED;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final AuthenticationService authenticationService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    @Override
    public AuthenticationResponse adminLogin(LoginRequest request) throws BusinessException {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = (User) authentication.getPrincipal();

        if (user.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BusinessException(ACCESS_DENIED);
        }

        return this.authenticationService.generateTokens(user);
    }

    @Override
    @Transactional
    public void promoteUser(String email) {

    }

    @Override
    @Transactional
    public void demoteUser(String email) {

    }
}
