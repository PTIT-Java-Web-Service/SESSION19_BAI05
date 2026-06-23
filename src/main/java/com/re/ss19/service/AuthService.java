package com.re.ss19.service;

import com.re.ss19.entity.RefreshTokenEntity;
import com.re.ss19.repository.RefreshTokenRepository;
import com.re.ss19.security.JwtUtil;
import com.re.ss19.security.TokenBlacklist;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class AuthService {

    private final JwtUtil jwtUtil;
    private final TokenBlacklist tokenBlacklist;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(JwtUtil jwtUtil, TokenBlacklist tokenBlacklist, RefreshTokenRepository refreshTokenRepository) {
        this.jwtUtil = jwtUtil;
        this.tokenBlacklist = tokenBlacklist;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public String login(String username) {
        String refreshToken = jwtUtil.generateRefreshToken(username);
        RefreshTokenEntity entity = new RefreshTokenEntity(
                refreshToken, username, Instant.now().plus(7, ChronoUnit.DAYS));
        refreshTokenRepository.save(entity);
        return refreshToken;
    }

    public String refreshAccessToken(String refreshTokenValue) {
        Optional<RefreshTokenEntity> optEntity = refreshTokenRepository.findByToken(refreshTokenValue);
        if (optEntity.isEmpty()) {
            throw new RuntimeException("Refresh token not found");
        }
        RefreshTokenEntity entity = optEntity.get();
        if (entity.isRevoked()) {
            throw new RuntimeException("Refresh token has been revoked");
        }
        if (entity.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token has expired");
        }
        return jwtUtil.generateAccessToken(entity.getUsername());
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.revokeByToken(refreshTokenValue);
        tokenBlacklist.add(refreshTokenValue);
    }

    @Transactional
    public void revokeAllSessions(String username) {
        refreshTokenRepository.revokeAllByUsername(username);
    }
}
