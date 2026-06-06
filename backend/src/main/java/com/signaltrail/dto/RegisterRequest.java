package com.signaltrail.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank String fullName, @Email String email, @Size(min=6) String password) {}
