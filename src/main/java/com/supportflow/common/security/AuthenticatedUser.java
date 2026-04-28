package com.supportflow.common.security;

import com.supportflow.users.enums.UserRole;
import com.supportflow.users.enums.UserStatus;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class AuthenticatedUser implements UserDetails {

    private final Long userId;
    private final String email;
    private final UserRole role;
    private final UserStatus status;
    private final Long customerId;

    public AuthenticatedUser(Long userId, String email, UserRole role, UserStatus status, Long customerId) {
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.status = status;
        this.customerId = customerId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE;
    }
}
