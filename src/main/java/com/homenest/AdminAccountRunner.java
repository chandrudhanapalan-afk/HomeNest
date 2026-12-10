
package com.homenest;

import com.homenest.entity.User;
import com.homenest.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountRunner {

    @Bean
    CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.existsByEmail("admin@homenest.com")) {
                System.out.println("Admin account already exists.");
                return;
            }

            User admin = new User();

            admin.setFullName("HomeNest Admin");
            admin.setEmail("admin@homenest.com");
            admin.setPassword(
                    passwordEncoder.encode("Admin@123")
            );
            admin.setPhone("9000000000");
            admin.setRole("ADMIN");
            admin.setIsActive(true);

            userRepository.save(admin);

            System.out.println("Admin account created successfully!");
        };
    }
}
