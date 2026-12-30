package com.eventpulse.auth.service;

import com.eventpulse.auth.dto.AuthDtos.*;
import com.eventpulse.auth.entity.UserAccount;
import com.eventpulse.auth.repository.UserAccountRepository;
import com.eventpulse.common.error.ApiException;
import com.eventpulse.common.kafka.EventMessages.UserRegisteredEvent;
import com.eventpulse.common.kafka.KafkaTopics;
import com.eventpulse.common.security.JwtUtil;
import com.eventpulse.common.security.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final boolean kafkaEnabled;

    public AuthService(
            UserAccountRepository userRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.enabled:true}") boolean kafkaEnabled
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepo.existsByEmailIgnoreCase(req.email().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        Role assignedRole = (req.role() == null || req.role() == Role.ADMIN) ? Role.STUDENT : req.role();

        UserAccount user = new UserAccount();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setOrganization(req.organization());
        user.setRole(assignedRole);
        user = userRepo.save(user);

        publishUserRegistered(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest req) {
        UserAccount user = userRepo.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        if (!user.isEnabled() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        return buildAuthResponse(user);
    }

    public UserProfile getProfile(Long userId) {
        return userRepo.findById(userId)
                .map(this::toProfile)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }

    public List<UserProfile> listUsers() {
        return userRepo.findAll().stream().map(this::toProfile).toList();
    }

    private AuthResponse buildAuthResponse(UserAccount user) {
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
        return new AuthResponse(token, "Bearer", jwtUtil.getExpirationMs(), toProfile(user));
    }

    private UserProfile toProfile(UserAccount u) {
        return new UserProfile(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getOrganization(), u.getRole(), u.getCreatedAt());
    }

    private void publishUserRegistered(UserAccount user) {
        if (!kafkaEnabled) return;
        try {
            UserRegisteredEvent event = new UserRegisteredEvent(
                    user.getId(), user.getFullName(), user.getEmail(), user.getRole().name(), Instant.now()
            );
            kafkaTemplate.send(KafkaTopics.USER_REGISTERED, user.getId().toString(), event);
        } catch (Exception ex) {
            log.warn("Kafka unavailable while publishing user.registered for {}: {}", user.getEmail(), ex.getMessage());
        }
    }
}
