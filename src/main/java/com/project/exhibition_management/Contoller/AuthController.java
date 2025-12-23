package com.project.exhibition_management.Contoller;

import com.project.exhibition_management.DTO.Auth.AuthRequest;
import com.project.exhibition_management.DTO.Auth.AuthResponse;
import com.project.exhibition_management.DTO.Auth.RegisterRequest;
import com.project.exhibition_management.DTO.User.UserResponse;
import com.project.exhibition_management.Services.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.authenticate(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/register-and-login")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registerAndLogin(@Valid @RequestBody RegisterRequest request) {
        return authService.registerAndLogin(request);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UserResponse getCurrentUser() {
        return authService.getCurrentUserResponse();
    }
}