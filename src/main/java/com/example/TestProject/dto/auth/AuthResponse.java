package com.example.TestProject.dto.auth;

import com.example.TestProject.dto.user.UserSummaryResponse;

public record AuthResponse(
        String token,
        long expiresInMillis,
        UserSummaryResponse user
) {
}
