package com.nordhamn.user;

import java.time.Duration;
import java.time.Instant;

import com.nordhamn.user.AuthController.LoginResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Duration TOKEN_LIFE = Duration.ofMinutes(15);

    private final OfficerRepository officers;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(OfficerRepository officers, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.officers = officers;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(String email, String password) {
        Officer officer = officers.findByEmail(email)
                .filter(Officer::isActive)
                .filter(o -> passwordEncoder.matches(password, o.getPasswordHash()))
                // same message for a wrong email and a wrong password, so nobody can find out which emails exist
                .orElseThrow(() -> new BadCredentialsException("Email or password is wrong"));

        return new LoginResponse(createToken(officer), TOKEN_LIFE.toSeconds(), officer.getRole().name());
    }

    private String createToken(Officer officer) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("nordhamn-user-service")
                .subject(officer.getEmail())
                .claim("role", officer.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_LIFE))
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
