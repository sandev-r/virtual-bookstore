package com.sandev.virtualbookstoreapp.admin.service;

import com.sandev.virtualbookstoreapp.auth.dto.request.LoginRequest;
import com.sandev.virtualbookstoreapp.auth.dto.response.AuthenticationResponse;
import com.sandev.virtualbookstoreapp.exception.BusinessException;

public interface AdminService {
    void promoteUser(String email);
    void demoteUser(String email);
    AuthenticationResponse adminLogin(LoginRequest loginRequest) throws BusinessException;
}
