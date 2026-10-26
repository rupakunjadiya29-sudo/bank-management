package com.bank.bankmanagement.config;

import com.bank.bankmanagement.entity.User;
import com.bank.bankmanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createAdmin(UserRepository userRepository) {

        return args -> {

            if (userRepository.findByUsername("admin").isEmpty()) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setPassword(
                        new BCryptPasswordEncoder()
                                .encode("admin123")
                );
                admin.setRole("ADMIN");

                userRepository.save(admin);
            }
        };
    }
}