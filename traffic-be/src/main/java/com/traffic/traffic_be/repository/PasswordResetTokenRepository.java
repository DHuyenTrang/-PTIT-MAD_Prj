package com.traffic.traffic_be.repository;

import com.traffic.traffic_be.entity.PasswordResetToken;
import com.traffic.traffic_be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Mo ta vai tro cua PasswordResetTokenRepository trong module hien tai. */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByOtpAndUserAndIsUsedFalse(String otp, User user);
    void deleteByUser(User user);
}
