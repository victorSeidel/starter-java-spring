package com.victorseidel.starter_project.controllers;

import com.victorseidel.starter_project.dto.user.UpdateUserRequestDTO;
import com.victorseidel.starter_project.dto.user.UserResponseDTO;
import com.victorseidel.starter_project.services.UserService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController
{
    private final UserService userService;

    public UserController(UserService userService)
    {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> findAll(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size)
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.findAll(page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("#id.equals(authentication.principal.id) or hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable UUID id)
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.findById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("#id.equals(authentication.principal.id) or hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateById(@PathVariable UUID id, @RequestBody @Valid UpdateUserRequestDTO dto)
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.updateById(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("#id.equals(authentication.principal.id) or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id)
    {
        userService.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}