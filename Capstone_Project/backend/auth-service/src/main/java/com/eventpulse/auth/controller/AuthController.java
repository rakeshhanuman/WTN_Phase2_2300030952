package com.eventpulse.auth.controller;

import com.eventpulse.auth.dto.AuthDtos.*;
import com.eventpulse.auth.service.AuthService;
import com.eventpulse.common.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserProfile me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return authService.getProfile(currentUser.userId());
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER','STAFF') or #id == authentication.principal.userId()")
    public UserProfile getUser(@PathVariable Long id) {
        return authService.getProfile(id);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    public List<UserProfile> listUsers() {
        return authService.listUsers();
    }
}
