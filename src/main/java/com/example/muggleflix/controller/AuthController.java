package com.example.muggleflix.controller;

import com.example.muggleflix.dto.auth.AuthResponse;
import com.example.muggleflix.dto.auth.LoginRequest;
import com.example.muggleflix.dto.auth.RegisterRequest;
import com.example.muggleflix.dto.user.UserResponse;
import com.example.muggleflix.entity.User;
import com.example.muggleflix.mapper.UserMapper;
import com.example.muggleflix.security.JwtService;
import com.example.muggleflix.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"})
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        log.debug("Register API called for email={}", request.getEmail());
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AuthResponse.builder()
                        .message("Registration successful")
                        .user(response)
                        .build());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        log.debug("Login API called for email={}", request.getEmail());
        User user = userService.login(request);
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(
                AuthResponse.builder()
                        .message("Login successful")
                        .token(token)
                        .user(userMapper.toResponse(user))
                        .build()
        );
    }
}
