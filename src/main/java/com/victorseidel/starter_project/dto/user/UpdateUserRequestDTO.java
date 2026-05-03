package com.victorseidel.starter_project.dto.user;

import jakarta.validation.constraints.Email;

public record UpdateUserRequestDTO(
        String name,

        @Email
        String email
) {}