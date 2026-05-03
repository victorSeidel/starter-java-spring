package com.victorseidel.starter_project.repositories;

import com.victorseidel.starter_project.models.RefreshToken;
import com.victorseidel.starter_project.models.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID>
{
    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}