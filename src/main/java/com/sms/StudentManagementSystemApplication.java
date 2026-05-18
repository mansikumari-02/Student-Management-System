package com.sms;

import com.sms.entity.Admin;
import com.sms.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Main entry point for the Student Management System application.
 * Bootstraps Spring Boot and seeds initial admin data.
 */
@SpringBootApplication(proxyBeanMethods = false)
public class StudentManagementSystemApplication {

    private static final Logger logger = LoggerFactory.getLogger(StudentManagementSystemApplication.class);

    static {
        java.io.File dataDir = new java.io.File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementSystemApplication.class, args);
        logger.info("======================================================");
        logger.info("  Student Management System Started Successfully!");
        logger.info("  URL : http://localhost:8080");
        logger.info("  Admin Login : [Configured in Database]");
        logger.info("======================================================");
    }

    /**
     * Seed default admin account if none exists.
     */
    @Bean
    public CommandLineRunner seedAdmin(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (adminRepository.count() == 0) {
                Admin admin = new Admin();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@sms.com");
                admin.setFullName("System Administrator");
                adminRepository.save(admin);
                logger.info("Default admin account initialized in the database.");
            }
        };
    }
}
