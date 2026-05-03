package com.victorseidel.starter_project.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.victorseidel.starter_project.models.User;

import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class TokenService
{
    @Value("${app.token.secret}")
    private String secret;

    @Value("${spring.application.name}")
    private String appName;

    public String generateAccessToken(User user)
    {
        try
        {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer(appName + "-issuer")
                    .withSubject(user.getEmail())
                    .withClaim("type", "access")
                    .withExpiresAt(Instant.now().plusSeconds(900))
                    .sign(algorithm);
        }
        catch (JWTCreationException e)
        {
            throw new RuntimeException("Error generating token: " + e);
        }
    }

    public String generateRefreshTokenValue()
    {
        return UUID.randomUUID().toString();
    }

    public String validateToken(String token)
    {
        try
        {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer(appName + "-issuer")
                    .withClaim("type", "access")
                    .build()
                    .verify(token)
                    .getSubject();
        }
        catch (JWTVerificationException exception)
        {
            return "";
        }
    }
}
