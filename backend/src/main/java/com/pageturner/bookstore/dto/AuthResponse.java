package com.pageturner.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Signed-in session: bearer token plus the customer profile")
public record AuthResponse(
        @Schema(description = "Send as 'Authorization: Bearer <token>'") String token,
        String tokenType,
        long expiresIn,
        UserDto user) {
}
