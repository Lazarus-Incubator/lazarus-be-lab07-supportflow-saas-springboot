package com.supportflow.users.service;

import com.supportflow.common.exception.NotFoundException;
import com.supportflow.users.dto.UserSummaryResponse;
import com.supportflow.users.entity.User;
import com.supportflow.users.enums.UserRole;
import com.supportflow.users.enums.UserStatus;
import com.supportflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User getRequiredUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("No se encontró el usuario con id " + userId + "."));
    }

    @Transactional(readOnly = true)
    public User getRequiredActiveSupportAgent(Long userId) {
        User user = getRequiredUser(userId);
        if (user.getRole() != UserRole.SUPPORT_AGENT) {
            throw new com.supportflow.common.exception.DomainException(
                    "INVALID_ASSIGNEE_ROLE",
                    "El usuario asignado debe tener rol SUPPORT_AGENT."
            );
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new com.supportflow.common.exception.DomainException(
                    "AGENT_NOT_ACTIVE",
                    "El agente asignado debe estar activo."
            );
        }
        return user;
    }

    public UserSummaryResponse toSummary(User user) {
        return new UserSummaryResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
