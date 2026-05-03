package com.victorseidel.starter_project.services;

import com.victorseidel.starter_project.models.User;
import com.victorseidel.starter_project.models.UserPrincipal;
import com.victorseidel.starter_project.repositories.UserRepository;

import lombok.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserPrincipalService implements UserDetailsService
{
    private final UserRepository userRepository;

    public UserPrincipalService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException
    {
        User user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return new UserPrincipal(user);
    }
}