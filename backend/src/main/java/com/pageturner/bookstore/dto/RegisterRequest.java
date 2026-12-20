package com.pageturner.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "New customer registration")
public record RegisterRequest(
        @NotBlank(message = "Enter your name.") @Size(max = 120) String name,
        @NotBlank(message = "Enter a valid email address.") @Email(message = "Enter a valid email address.") @Size(max = 254) String email,
        @Schema(description = "At least 8 characters", format = "password")
        @NotBlank(message = "Password must be at least 8 characters.")
        @Size(min = 8, max = 72, message = "Password must be 8-72 characters.") String password) {
}
