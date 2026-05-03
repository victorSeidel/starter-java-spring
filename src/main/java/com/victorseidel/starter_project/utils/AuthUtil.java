package com.victorseidel.starter_project.utils;

import com.victorseidel.starter_project.exceptions.ForbiddenException;
import com.victorseidel.starter_project.models.User;
import com.victorseidel.starter_project.models.UserPrincipal;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuthUtil
{
    public static UserPrincipal getAuthenticatedPrincipal()
    {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) throw new ForbiddenException("Unauthenticated user");

        return principal;
    }

    public static User getAuthenticatedUser()
    {
        return getAuthenticatedPrincipal().user();
    }

    public static UUID getAuthenticatedUserId()
    {
        return getAuthenticatedPrincipal().getId();
    }
}
