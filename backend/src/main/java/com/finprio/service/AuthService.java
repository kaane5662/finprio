package com.finprio.service;

import com.finprio.dto.AuthDtos;
import com.finprio.model.User;
import com.finprio.model.UserSession;
import com.finprio.repository.UserRepository;
import com.finprio.repository.UserSessionRepository;
import com.finprio.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${finprio.jwt.cookie-name:finprio_token}")
    private String cookieName;

    @Value("${finprio.jwt.cookie-secure:false}")
    private boolean cookieSecure;

    public AuthService(UserRepository userRepository,
                       UserSessionRepository sessionRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthDtos.AuthResponse signup(AuthDtos.SignupRequest req, HttpServletResponse response) {
        if (userRepository.existsByEmailIgnoreCase(req.getEmail().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User();
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName() != null && !req.getFullName().trim().isEmpty()
                ? req.getFullName().trim()
                : req.getEmail().split("@")[0]);
        user.setBudget(req.getBudget() != null ? req.getBudget() : 4000.0);
        user.setVerifiedAt(Instant.now());
        user = userRepository.save(user);

        String token = createStatefulSessionCookie(user, response);
        return new AuthDtos.AuthResponse(AuthDtos.UserResponse.from(user), token, "Account created and authenticated.");
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req, HttpServletResponse response) {
        User user = userRepository.findByEmailIgnoreCase(req.getEmail().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        String token = createStatefulSessionCookie(user, response);
        return new AuthDtos.AuthResponse(AuthDtos.UserResponse.from(user), token, "Signed in successfully.");
    }

    @Transactional
    public void signout(String tokenId, User user, HttpServletResponse response) {
        if (tokenId != null) {
            sessionRepository.findByTokenId(tokenId).ifPresent(session -> {
                session.setRevokedAt(Instant.now());
                sessionRepository.save(session);
            });
        } else if (user != null) {
            sessionRepository.findByUserIdAndRevokedAtIsNull(user.getId()).forEach(session -> {
                session.setRevokedAt(Instant.now());
                sessionRepository.save(session);
            });
        }
        clearSessionCookie(response);
    }

    @Transactional
    public AuthDtos.UserResponse updateSettings(User user, AuthDtos.UpdateSettingsRequest req) {
        if (req.getFullName() != null && !req.getFullName().trim().isEmpty()) {
            user.setFullName(req.getFullName().trim());
        }
        if (req.getBudget() != null && req.getBudget() >= 0) {
            user.setBudget(req.getBudget());
        }
        if (req.getCurrency() != null && !req.getCurrency().trim().isEmpty()) {
            user.setCurrency(req.getCurrency().trim().toUpperCase());
        }
        if (req.getRiskTolerance() != null && !req.getRiskTolerance().trim().isEmpty()) {
            user.setRiskTolerance(req.getRiskTolerance().trim().toUpperCase());
        }
        if (req.getNudgeFrequency() != null && !req.getNudgeFrequency().trim().isEmpty()) {
            user.setNudgeFrequency(req.getNudgeFrequency().trim().toUpperCase());
        }
        if (req.getNewPassword() != null && !req.getNewPassword().trim().isEmpty()) {
            if (req.getCurrentPassword() == null || !passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
            }
            if (req.getNewPassword().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be at least 6 characters.");
            }
            user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        }
        user = userRepository.save(user);
        return AuthDtos.UserResponse.from(user);
    }

    private String createStatefulSessionCookie(User user, HttpServletResponse response) {
        String tokenId = UUID.randomUUID().toString();
        UserSession session = new UserSession();
        session.setUser(user);
        session.setTokenId(tokenId);
        session.setExpiresAt(Instant.now().plusMillis(jwtService.getExpirationMs()));
        sessionRepository.save(session);

        String jwt = jwtService.generateToken(user, tokenId);
        ResponseCookie cookie = ResponseCookie.from(cookieName, jwt)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(jwtService.getExpirationMs() / 1000)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return jwt;
    }

    private void clearSessionCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
