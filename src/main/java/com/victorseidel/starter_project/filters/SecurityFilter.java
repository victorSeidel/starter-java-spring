package com.victorseidel.starter_project.filters;

import com.victorseidel.starter_project.services.CookieService;
import com.victorseidel.starter_project.services.TokenService;
import com.victorseidel.starter_project.services.UserPrincipalService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter
{
    private final UserPrincipalService userPrincipalService;
    private final CookieService cookieService;
    private final TokenService tokenService;

    public SecurityFilter(UserPrincipalService userPrincipalService, CookieService cookieService, TokenService tokenService)
    {
        this.userPrincipalService = userPrincipalService;
        this.cookieService = cookieService;
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException
    {
        try
        {
            cookieService.extractAccessToken(request)
                .map(tokenService::validateToken)
                .filter(username -> !username.isBlank())
                .map(userPrincipalService::loadUserByUsername)
                .ifPresent(principal -> {
                    var auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                });
        }
        catch (Exception ex)
        {
            logger.warn("Authentication failed", ex);
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
