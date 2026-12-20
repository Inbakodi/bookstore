package com.pageturner.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Enter your email.") @Size(max = 254) String email,
        @Schema(format = "password") @NotBlank(message = "Enter your password.") @Size(max = 72) String password) {
}
