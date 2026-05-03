package com.victorseidel.starter_project.types;

import lombok.Getter;

@Getter
public enum UserRole
{
    ADMIN("admin"),
    USER("user");

    private final String role;

    UserRole(String role) { this.role = role; }
}
