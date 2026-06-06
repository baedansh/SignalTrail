package com.signaltrail.controller;
import com.signaltrail.dto.*;import com.signaltrail.service.AuthService;import jakarta.validation.Valid;import lombok.RequiredArgsConstructor;import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController { private final AuthService authService;
  @Operation(summary = "Register user", description = "Creates a new USER account and returns JWT token.")
  @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest req){ return authService.register(req); }
  @Operation(summary = "Login user", description = "Authenticates user credentials and returns JWT token.")
  @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest req){ return authService.login(req); }
}
