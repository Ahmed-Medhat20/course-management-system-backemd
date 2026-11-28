package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.AuthResponse;
import com.ahmedmedhat.course_management_system.dto.LoginRequest;
import com.ahmedmedhat.course_management_system.dto.RegisterRequest;
import com.ahmedmedhat.course_management_system.dto.UserResponse;
import com.ahmedmedhat.course_management_system.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Registration and login APIs")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest registerRequest){

        UserResponse response = authService.register(registerRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }
}
