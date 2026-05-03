package com.victorseidel.starter_project.controllers;

import com.victorseidel.starter_project.dto.user.LoginRequestDTO;
import com.victorseidel.starter_project.dto.user.RegisterRequestDTO;
import com.victorseidel.starter_project.dto.user.LoginResponseDTO;
import com.victorseidel.starter_project.dto.user.UserResponseDTO;

import com.victorseidel.starter_project.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController
{
    private final AuthService authService;

    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid RegisterRequestDTO registerDTO)
    {
        authService.register(registerDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO loginDTO, HttpServletResponse response)
    {
        return ResponseEntity.status(HttpStatus.OK).body(authService.login(loginDTO, response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(HttpServletRequest request, HttpServletResponse response)
    {
        authService.refresh(request, response);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response)
    {
        authService.logout(response);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
