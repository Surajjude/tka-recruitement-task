package com.sawai.insurance.config;

import com.sawai.insurance.entity.User;
import com.sawai.insurance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

/**
 * Seeds the users table with initial ADMIN and AGENT accounts on first run.
 * Only inserts if the table is empty — no hardcoded mock data for business entities.
 */
@Configuration
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = new User("admin", "admin123", "ADMIN", null);
            User agent = new User("agent", "agent123", "AGENT", null);
            userRepository.save(admin);
            userRepository.save(agent);
            System.out.println("══════════════════════════════════════════");
            System.out.println("  ✅ Default users created:");
            System.out.println("  ADMIN → username: admin, password: admin123");
            System.out.println("  AGENT → username: agent, password: agent123");
            System.out.println("══════════════════════════════════════════");
        }
    }
}
