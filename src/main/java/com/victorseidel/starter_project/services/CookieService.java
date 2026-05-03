package com.victorseidel.starter_project.services;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;

@Service
public class CookieService
{
    @Value("${app.cookie.access-token.name:access_token}")
    private String accessTokenCookieName;

    @Value("${app.cookie.refresh-token.name:refresh_token}")
    private String refreshTokenCookieName;

    @Value("${app.cookie.refresh-token.path:/api/auth/refresh}")
    private String refreshTokenPath;

    @Value("${app.cookie.secure:true}")
    private boolean secure;

    @Value("${app.cookie.same-site:Strict}")
    private String sameSite;

    public void setAccessToken(HttpServletResponse response, String token)
    {
        Cookie cookie = buildCookie(accessTokenCookieName, token, 15 * 60);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    public void setRefreshToken(HttpServletResponse response, String token)
    {
        Cookie cookie = buildCookie(refreshTokenCookieName, token, 7 * 24 * 3600);
        cookie.setPath(refreshTokenPath);
        response.addCookie(cookie);
    }

    public void clearTokens(HttpServletResponse response)
    {
        Cookie accessCookie = buildCookie(accessTokenCookieName, "", 0);
        accessCookie.setPath("/");
        response.addCookie(accessCookie);

        Cookie refreshCookie = buildCookie(refreshTokenCookieName, "", 0);
        refreshCookie.setPath(refreshTokenPath);
        response.addCookie(refreshCookie);
    }

    private Cookie buildCookie(String name, String value, int maxAge)
    {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setMaxAge(maxAge);
        cookie.setAttribute("SameSite", sameSite);
        return cookie;
    }

    public Optional<String> extractAccessToken(HttpServletRequest request)
    {
        return extractCookie(request, accessTokenCookieName);
    }

    public Optional<String> extractRefreshToken(HttpServletRequest request)
    {
        return extractCookie(request, refreshTokenCookieName);
    }

    private Optional<String> extractCookie(HttpServletRequest request, String name)
    {
        if (request.getCookies() == null) return Optional.empty();

        return Arrays.stream(request.getCookies())
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .filter(v -> v != null && !v.isBlank())
                .findFirst();
    }
}
