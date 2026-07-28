package com.smart.tutor.identity.dto;

/**
 * Matches the frontend's expected POST /api/auth/login and /register
 * response body: { user: AuthUser, tokens: { accessToken, refreshToken } }
 * (see src/services/authService.ts and src/types/auth.types.ts).
 *
 * accessToken is short-lived (app.jwt.expiration-minutes, default 60m);
 * refreshToken is long-lived (app.jwt.refresh-expiration-minutes, default
 * 7d) and can only be redeemed at POST /api/auth/refresh for a new
 * accessToken -- see JwtService.generateRefreshToken /
 * validateRefreshTokenAndGetEmail.
 */
public class AuthResponse {

    private UserResponse user;
    private Tokens tokens;

    public AuthResponse() {}

    public AuthResponse(String accessToken, String refreshToken, UserResponse user) {
        this.user = user;
        this.tokens = new Tokens(accessToken, refreshToken);
    }

    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }

    public Tokens getTokens() { return tokens; }
    public void setTokens(Tokens tokens) { this.tokens = tokens; }

    public static class Tokens {
        private String accessToken;
        private String refreshToken;

        public Tokens() {}

        public Tokens(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }

        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    }
}
