package com.wipro.student;

import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final Map<String, String[]> users;   // username -> {password hash, role}
    private final SecretKeySpec key;

    public AuthController(@Value("${app.jwt.secret}") String secret) {
        key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        // Demo accounts for practice only
        users = Map.of(
            "admin", new String[]{encoder.encode("admin123"), "ADMIN"},
            "faculty", new String[]{encoder.encode("faculty123"), "FACULTY"},
            "student", new String[]{encoder.encode("student123"), "STUDENT"});
    }

    public record Login(String username, String password) { }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Login login) {
        String[] user = login.username() == null ? null : users.get(login.username());
        if (user == null || login.password() == null || !encoder.matches(login.password(), user[0])) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(login.username()).issuedAt(now).expiresAt(now.plusSeconds(3600))
            .claim("roles", List.of(user[1])).build();
        String token = new NimbusJwtEncoder(new ImmutableSecret<>(key))
            .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
        return Map.of("token", token, "role", user[1]);
    }
}
