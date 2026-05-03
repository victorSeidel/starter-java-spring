package com.victorseidel.starter_project.audit;

import com.victorseidel.starter_project.models.UserPrincipal;
import lombok.NonNull;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class AuditorAwareImpl implements AuditorAware<UUID>
{
    @Override
    public @NonNull Optional<UUID> getCurrentAuditor()
    {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return Optional.empty();

        Object principal = auth.getPrincipal();
        if (principal instanceof UserPrincipal user) return Optional.of(user.getId());

        return Optional.empty();
    }
}