package com.spms.service;

import com.spms.dto.AuthResponse;
import com.spms.dto.LoginRequest;
import com.spms.dto.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);
    AuthResponse login(LoginRequest request);
}
