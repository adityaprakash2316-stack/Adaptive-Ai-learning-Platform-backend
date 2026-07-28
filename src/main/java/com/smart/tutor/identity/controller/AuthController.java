package com.smart.tutor.identity.controller;

import com.smart.tutor.identity.dto.AuthResponse;
import com.smart.tutor.identity.dto.LoginRequest;
import com.smart.tutor.identity.dto.RefreshTokenRequest;
import com.smart.tutor.identity.dto.RegisterRequest;
import com.smart.tutor.identity.dto.UserResponse;
import com.smart.tutor.identity.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails principal) {
        return ResponseEntity.ok(authService.currentUser(principal.getUsername()));
    }

    // Tokens are stateless JWTs with no server-side session/blacklist, so
    // there's nothing to invalidate here -- this exists purely so the
    // frontend's authService.logout() (POST /api/auth/logout) gets a 200
    // instead of a 404. The frontend already clears its local tokens
    // regardless of this call's result.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().build();
    }
}
