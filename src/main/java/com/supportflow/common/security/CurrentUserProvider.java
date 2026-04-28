package com.supportflow.common.security;

import com.supportflow.common.exception.DomainException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    public AuthenticatedUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser authenticatedUser)) {
            throw new DomainException("AUTHENTICATION_FAILED", "No existe un usuario autenticado en el contexto.");
        }
        return authenticatedUser;
    }
}
