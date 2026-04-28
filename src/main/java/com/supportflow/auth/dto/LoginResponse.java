package com.supportflow.auth.dto;

public record LoginResponse(
        String token,
        AuthUserResponse user
) {
}
