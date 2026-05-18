package com.sms.repository;

import com.sms.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Admin entity.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Find admin by username for authentication.
     */
    Optional<Admin> findByUsername(String username);

    /**
     * Check if username already exists.
     */
    boolean existsByUsername(String username);

    /**
     * Find admin by email.
     */
    Optional<Admin> findByEmail(String email);
}
