package com.eventpulse.auth.config;

import com.eventpulse.auth.entity.UserAccount;
import com.eventpulse.auth.repository.UserAccountRepository;
import com.eventpulse.common.security.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserAccountRepository repo, PasswordEncoder encoder) {
        return args -> {
            seedIfMissing(repo, encoder, "Priya Sharma", "organizer@eventpulse.io", "Organizer@123", "+91-9876543210", "TechConf India", Role.ORGANIZER);
            seedIfMissing(repo, encoder, "Aarav Patel", "student@eventpulse.io", "Student@123", "+91-9811122233", "VIT Computer Science", Role.STUDENT);
            seedIfMissing(repo, encoder, "Meera Nair", "staff@eventpulse.io", "Staff@123", "+91-9822233344", "EventPulse Gate Ops", Role.STAFF);
            seedIfMissing(repo, encoder, "Platform Admin", "admin@eventpulse.io", "Admin@123", "+91-9800011122", "EventPulse HQ", Role.ADMIN);
        };
    }

    private void seedIfMissing(UserAccountRepository repo, PasswordEncoder encoder, String name, String email, String pass, String phone, String org, Role role) {
        if (repo.existsByEmailIgnoreCase(email)) return;
        UserAccount u = new UserAccount();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(pass));
        u.setPhone(phone);
        u.setOrganization(org);
        u.setRole(role);
        repo.save(u);
    }
}
