package com.boghdady.awsqs.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        String username,
        String role
) {
}

