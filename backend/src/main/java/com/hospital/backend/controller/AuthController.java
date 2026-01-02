package com.hospital.backend.controller;

import com.hospital.backend.dto.AuthResponse;
import com.hospital.backend.dto.AuthUser;
import com.hospital.backend.dto.LoginRequest;
import com.hospital.backend.dto.RegisterRequest;
import com.hospital.backend.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthUser user;
        try {
            user = authService.login(request);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(AuthResponse.fail(ex.getMessage()));
        }

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(AuthResponse.fail("账号或密码错误"));
        }

        return ResponseEntity.ok(AuthResponse.ok(user));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        try {
            AuthUser user = authService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(AuthResponse.ok(user));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(AuthResponse.fail(ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(AuthResponse.fail(ex.getMessage()));
        }
    }
}
