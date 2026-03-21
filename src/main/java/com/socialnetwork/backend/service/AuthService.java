package com.socialnetwork.backend.service;

import com.socialnetwork.backend.dto.request.LoginRequest;
import com.socialnetwork.backend.dto.request.RegisterRequest;
import com.socialnetwork.backend.dto.response.AuthResponse;
import com.socialnetwork.backend.entity.User;

public interface AuthService {

    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse getCurrentUser(User user);
}