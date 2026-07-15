package com.customerops.config;

import com.customerops.model.Role;
import com.customerops.model.UserAccount;
import com.customerops.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    @Profile("!test")
    CommandLineRunner seedUsers(UserAccountRepository users, PasswordEncoder encoder) {
        return args -> {
            if (!users.existsByUsername("admin")) {
                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                users.save(admin);
            }
            if (!users.existsByUsername("agent")) {
                UserAccount agent = new UserAccount();
                agent.setUsername("agent");
                agent.setPasswordHash(encoder.encode("agent123"));
                agent.setRole(Role.AGENT);
                users.save(agent);
            }
        };
    }
}
