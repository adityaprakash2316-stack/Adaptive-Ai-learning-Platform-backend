package com.smart.tutor.identity.service;

import com.smart.tutor.identity.dto.AuthResponse;
import com.smart.tutor.identity.dto.LoginRequest;
import com.smart.tutor.identity.dto.RegisterRequest;
import com.smart.tutor.identity.dto.UserResponse;
import com.smart.tutor.identity.exception.EmailAlreadyRegisteredException;
import com.smart.tutor.identity.exception.InvalidCredentialsException;
import com.smart.tutor.identity.model.User;
import com.smart.tutor.identity.repository.UserRepository;
import com.smart.tutor.identity.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyRegisteredException("An account already exists for " + request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(request.getRole());
        user.setStudentId(request.getStudentId());
        user = userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(token, refreshToken, UserResponse.from(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                userRepository.save(user);
            });
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(token, refreshToken, UserResponse.from(user));
    }

    public UserResponse currentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        return UserResponse.from(user);
    }

    /**
     * Redeems a refresh token (see JwtService.validateRefreshTokenAndGetEmail)
     * for a brand new access+refresh pair. Called from POST /api/auth/refresh
     * by the frontend's refreshInterceptor.ts after a 401 on the real API.
     */
    public AuthResponse refresh(String refreshToken) {
        String email = jwtService.validateRefreshTokenAndGetEmail(refreshToken);
        if (email == null) {
            throw new InvalidCredentialsException("Refresh token is invalid or expired");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Refresh token is invalid or expired"));

        String newAccessToken = jwtService.generateToken(user.getEmail(), user.getRole().name());
        String newRefreshToken = jwtService.generateRefreshToken(user.getEmail());
        return new AuthResponse(newAccessToken, newRefreshToken, UserResponse.from(user));
    }
}
