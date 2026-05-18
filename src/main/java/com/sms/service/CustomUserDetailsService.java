package com.sms.service;

import com.sms.entity.Admin;
import com.sms.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Custom UserDetailsService implementation for Spring Security.
 * Loads admin user from database during authentication.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final AdminRepository adminRepository;

    /**
     * Load user by username for Spring Security authentication.
     * @param username the admin username
     * @return UserDetails for authentication
     * @throws UsernameNotFoundException if admin not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Attempting to load user: {}", username);

        Admin admin = adminRepository.findByUsername(username)
            .orElseThrow(() -> {
                logger.warn("Login failed – user not found: {}", username);
                return new UsernameNotFoundException("Invalid username or password.");
            });

        if (!Boolean.TRUE.equals(admin.getIsActive())) {
            logger.warn("Inactive admin tried to login: {}", username);
            throw new UsernameNotFoundException("Account is disabled.");
        }

        return new User(
            admin.getUsername(),
            admin.getPassword(),
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }
}
