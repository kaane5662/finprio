package com.finprio.controller;

import com.finprio.dto.AuthDtos;
import com.finprio.model.User;
import com.finprio.security.AuthInterceptor;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/Auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthDtos.AuthResponse> signup(@Valid @RequestBody AuthDtos.SignupRequest req,
                                                        HttpServletResponse response) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(req, response));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest req,
                                                       HttpServletResponse response) {
        return ResponseEntity.ok(authService.login(req, response));
    }

    @PutMapping("/signout")
    @RequireAuth
    public ResponseEntity<Map<String, String>> signoutPut(@CurrentUser User user,
                                                          HttpServletRequest request,
                                                          HttpServletResponse response) {
        String tokenId = (String) request.getAttribute(AuthInterceptor.ATTR_TOKEN_ID);
        authService.signout(tokenId, user, response);
        return ResponseEntity.ok(Collections.singletonMap("message", "Signed out and session revoked."));
    }

    @PostMapping("/signout")
    @RequireAuth
    public ResponseEntity<Map<String, String>> signoutPost(@CurrentUser User user,
                                                           HttpServletRequest request,
                                                           HttpServletResponse response) {
        return signoutPut(user, request, response);
    }

    @GetMapping("/me")
    @RequireAuth
    public ResponseEntity<AuthDtos.UserResponse> me(@CurrentUser User user) {
        return ResponseEntity.ok(AuthDtos.UserResponse.from(user));
    }

    @PutMapping("/settings")
    @RequireAuth
    public ResponseEntity<AuthDtos.UserResponse> updateSettings(@CurrentUser User user,
                                                                @RequestBody AuthDtos.UpdateSettingsRequest req) {
        return ResponseEntity.ok(authService.updateSettings(user, req));
    }
}
