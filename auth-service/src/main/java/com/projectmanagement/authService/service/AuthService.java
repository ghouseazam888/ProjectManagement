
package com.projectmanagement.authService.service;

import com.projectmanagement.authService.dto.AuthResponse;
import com.projectmanagement.authService.dto.LoginRequest;
import com.projectmanagement.authService.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshAccessToken(String refreshToken);
    
    void logout(String email);
}
