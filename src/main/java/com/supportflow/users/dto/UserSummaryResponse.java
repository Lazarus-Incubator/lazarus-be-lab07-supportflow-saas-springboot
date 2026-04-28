package com.supportflow.users.dto;

import com.supportflow.users.enums.UserRole;

public record UserSummaryResponse(
        Long id,
        String fullName,
        String email,
        UserRole role
) {
}
