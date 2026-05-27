package com.traffic.traffic_be.repository;


import com.traffic.traffic_be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/** Mo ta vai tro cua UserRepository trong module hien tai. */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}