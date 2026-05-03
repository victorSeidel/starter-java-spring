package com.victorseidel.starter_project.models;

import lombok.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record UserPrincipal(User user) implements UserDetails
{
    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities()
    {
        return switch (user.getRole())
        {
            case ADMIN -> List.of(
                    new SimpleGrantedAuthority("ROLE_ADMIN"),
                    new SimpleGrantedAuthority("ROLE_USER"));

            case USER -> List.of(
                    new SimpleGrantedAuthority("ROLE_USER"));
        };
    }

    @Override
    public @NonNull String getUsername() { return user.getEmail(); }

    @Override
    public String getPassword() { return user.getPassword(); }

    @Override
    public boolean isAccountNonExpired() { return UserDetails.super.isAccountNonExpired(); }

    @Override
    public boolean isAccountNonLocked() { return UserDetails.super.isAccountNonLocked(); }

    @Override
    public boolean isCredentialsNonExpired() { return UserDetails.super.isCredentialsNonExpired(); }

    @Override
    public boolean isEnabled() { return user.getDeletedAt() == null; }

    public UUID getId() { return user.getId(); }
}
