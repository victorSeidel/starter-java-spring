package com.victorseidel.starter_project.services;

import com.victorseidel.starter_project.models.RefreshToken;
import com.victorseidel.starter_project.models.User;
import com.victorseidel.starter_project.repositories.RefreshTokenRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RefreshTokenService
{
    @Value("${app.token.refresh.expiration-days:7}")
    private int expirationDays;

    private final RefreshTokenRepository refreshTokenRepository;

    private final TokenService tokenService;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, TokenService tokenService)
    {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
    }

    @Transactional
    public RefreshToken create(User user)
    {
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(tokenService.generateRefreshTokenValue());
        refreshToken.setExpiresAt(Instant.now().plusSeconds(expirationDays * 86400L));

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken validate(String token)
    {
        return refreshTokenRepository.findByToken(token)
                .filter(rt -> rt.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new RuntimeException("Refresh token inválido ou expirado"));
    }
}
