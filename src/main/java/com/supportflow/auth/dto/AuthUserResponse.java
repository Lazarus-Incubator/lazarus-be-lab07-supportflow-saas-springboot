package com.supportflow.auth.dto;

import com.supportflow.users.enums.UserRole;

public record AuthUserResponse(
        Long id,
        String fullName,
        String email,
        UserRole role
) {
}
