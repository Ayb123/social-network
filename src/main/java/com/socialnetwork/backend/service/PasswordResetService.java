package com.socialnetwork.backend.service;

import com.socialnetwork.backend.dto.request.ForgotPasswordRequest;
import com.socialnetwork.backend.dto.request.ResetPasswordRequest;

public interface PasswordResetService {

    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}