package com.victorseidel.starter_project.services;

import com.victorseidel.starter_project.dto.user.LoginRequestDTO;
import com.victorseidel.starter_project.dto.user.RegisterRequestDTO;
import com.victorseidel.starter_project.dto.user.LoginResponseDTO;
import com.victorseidel.starter_project.exceptions.NotFoundException;
import com.victorseidel.starter_project.models.RefreshToken;
import com.victorseidel.starter_project.models.User;

import com.victorseidel.starter_project.models.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class AuthService
{
    private final AuthenticationManager authenticationManager;

    private final CookieService cookieService;
    private final RefreshTokenService refreshTokenService;
    private final TokenService tokenService;
    private final UserService userService;

    public AuthService(AuthenticationManager authenticationManager, CookieService cookieService, RefreshTokenService refreshTokenService,
        TokenService tokenService, UserService userService)
    {
        this.authenticationManager = authenticationManager;
        this.cookieService = cookieService;
        this.refreshTokenService = refreshTokenService;
        this.tokenService = tokenService;
        this.userService = userService;
    }

    public void register(RegisterRequestDTO registerDTO)
    {
        userService.save(registerDTO);
    }

    public LoginResponseDTO login(LoginRequestDTO loginDTO, HttpServletResponse response)
    {
        var usernamePassword = new UsernamePasswordAuthenticationToken(loginDTO.email(), loginDTO.password());

        var authentication = authenticationManager.authenticate(usernamePassword);
        if (!(authentication.getPrincipal() instanceof UserPrincipal(User user))) throw new NotFoundException("User not found");

        String accessToken = tokenService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.create(user);

        cookieService.setAccessToken(response, accessToken);
        cookieService.setRefreshToken(response, refreshToken.getToken());

        return new LoginResponseDTO(true, null);
    }

    public void refresh(HttpServletRequest request, HttpServletResponse response)
    {
        String rawRefreshToken = cookieService.extractRefreshToken(request).orElseThrow(() -> new RuntimeException("Refresh token missing"));

        RefreshToken refreshToken = refreshTokenService.validate(rawRefreshToken);
        User user = refreshToken.getUser();

        RefreshToken newRefreshToken = refreshTokenService.create(user);
        String newAccessToken = tokenService.generateAccessToken(user);

        cookieService.setAccessToken(response, newAccessToken);
        cookieService.setRefreshToken(response, newRefreshToken.getToken());
    }

    public void logout(HttpServletResponse response)
    {
        cookieService.clearTokens(response);
    }
}
