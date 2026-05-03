package com.victorseidel.starter_project.services;

import com.victorseidel.starter_project.dto.user.RegisterRequestDTO;
import com.victorseidel.starter_project.dto.user.UpdateUserRequestDTO;
import com.victorseidel.starter_project.dto.user.UserResponseDTO;
import com.victorseidel.starter_project.exceptions.BadRequestException;
import com.victorseidel.starter_project.exceptions.NotFoundException;
import com.victorseidel.starter_project.models.User;
import com.victorseidel.starter_project.repositories.UserRepository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService
{
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserService(PasswordEncoder passwordEncoder, UserRepository userRepository)
    {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public void save(RegisterRequestDTO dto)
    {
        userRepository.findByEmail(dto.email()).ifPresent(u -> { throw new BadRequestException("Email already registered"); });

        String encryptedPassword = passwordEncoder.encode(dto.password());

        User newUser = User.builder().name(dto.name()).email(dto.email()).password(encryptedPassword).role(dto.role()).build();
        userRepository.save(newUser);
    }

    public List<UserResponseDTO> findAll(int page, int size)
    {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAllByDeletedAtIsNull(pageable).map(this::toUserResponseDTO).getContent();
    }

    public UserResponseDTO findById(UUID id)
    {
        User user = userRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new NotFoundException("User not found"));
        return toUserResponseDTO(user);
    }

    @Transactional
    public UserResponseDTO updateById(UUID id, UpdateUserRequestDTO dto)
    {
        User user = userRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new NotFoundException("User not found"));

        user.setName(dto.name());
        user.setEmail(dto.email());

        return toUserResponseDTO(userRepository.save(user));
    }

    @Transactional
    public void deleteById(UUID id)
    {
        int affected = userRepository.softDeleteById(id);
        if (affected == 0) throw new NotFoundException("User not found");
    }

    private UserResponseDTO toUserResponseDTO(User user)
    {
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail());
    }
}