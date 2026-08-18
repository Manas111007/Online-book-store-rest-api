package com.bookstore.controller;
import com.bookstore.dto.AuthRequest;
import com.bookstore.dto.AuthResponse;
import com.bookstore.dto.RegisterRequest;
import com.bookstore.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor @Tag(name = "Authentication")
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) { return new ResponseEntity<>(authService.register(request), HttpStatus.CREATED); }
    @PostMapping("/login") public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) { return ResponseEntity.ok(authService.login(request)); }
}