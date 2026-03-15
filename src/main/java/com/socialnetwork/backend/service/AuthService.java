package com.socialnetwork.backend.service;

import com.socialnetwork.backend.dto.request.LoginRequest;
import com.socialnetwork.backend.dto.request.RegisterRequest;
import com.socialnetwork.backend.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}