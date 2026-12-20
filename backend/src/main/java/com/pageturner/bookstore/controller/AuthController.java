package com.pageturner.bookstore.controller;

import com.pageturner.bookstore.dto.AuthResponse;
import com.pageturner.bookstore.dto.LoginRequest;
import com.pageturner.bookstore.dto.RegisterRequest;
import com.pageturner.bookstore.exception.InvalidCredentialsException;
import com.pageturner.bookstore.security.LoginAttemptLimiter;
import com.pageturner.bookstore.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Register and sign in. Returns a bearer token for the other endpoints.")
public class AuthController {

    private final AuthService auth;
    private final LoginAttemptLimiter limiter;

    public AuthController(AuthService auth, LoginAttemptLimiter limiter) {
        this.auth = auth;
        this.limiter = limiter;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an account (earns 200 welcome gift points)",
            description = "409 if the email is already registered.")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return auth.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in", description = "401 with a generic message for any wrong email/password. After 5 failures in 15 minutes for the same email + address: 429 with Retry-After.")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String address = http.getRemoteAddr();
        limiter.checkAllowed(request.email(), address);
        try {
            AuthResponse response = auth.login(request);
            limiter.recordSuccess(request.email(), address);
            return response;
        } catch (InvalidCredentialsException e) {
            limiter.recordFailure(request.email(), address);
            throw e;
        }
    }
}
