
package com.projectmanagement.authService.serviceImpl;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import lombok.RequiredArgsConstructor;

import com.projectmanagement.authService.dto.*;
import com.projectmanagement.authService.entity.User;
import com.projectmanagement.authService.repository.UserRepository;
import com.projectmanagement.authService.security.JwtService;
import com.projectmanagement.authService.service.AuthService;
import com.projectmanagement.authService.exception.EmailAlreadyExistsException;
import com.projectmanagement.authService.exception.InvalidCredentialsException;
import com.projectmanagement.authService.exception.InvalidTokenException;
import com.projectmanagement.authService.exception.UserNotFoundException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();

        User savedUser = userRepository.save(user);

        return AuthResponse.builder()
                .userId(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Override
    public AuthResponse refreshAccessToken(String refreshToken) {

        // 1. Validate refresh token
        if (!jwtService.isRefreshTokenValid(refreshToken)) {
            throw new InvalidCredentialsException(
                    "Invalid or expired refresh token");
        }

        // 2. Extract email from refresh token
        String email = jwtService.extractEmail(refreshToken);

        // 3. Find user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // 4. Check token version
        Long tokenVersion = jwtService.extractTokenVersion(refreshToken);

        if (tokenVersion == null ||
                !tokenVersion.equals(user.getTokenVersion())) {

        	throw new InvalidTokenException("Invalid or expired refresh token");
        }

        // 5. Increment token version to invalidate old tokens
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);

        // 6. Generate new access token
        String newAccessToken = jwtService.generateAccessToken(user);

        // 7. Generate new refresh token
        String newRefreshToken = jwtService.generateRefreshToken(user);

        // 8. Return both new tokens
        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    @Override
    public void logout(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setTokenVersion(user.getTokenVersion() + 1);

        userRepository.save(user);
    }
}
