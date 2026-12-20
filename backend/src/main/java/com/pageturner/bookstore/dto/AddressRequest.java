package com.pageturner.bookstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Same required fields as the frontend address form: fullName, line1, city, state, postalCode. */
public record AddressRequest(
        @Size(max = 50) String label,
        @NotBlank(message = "Required") @Size(max = 120) String fullName,
        @NotBlank(message = "Required") @Size(max = 200) String line1,
        @NotBlank(message = "Required") @Size(max = 100) String city,
        @NotBlank(message = "Required") @Size(max = 100) String state,
        @NotBlank(message = "Required") @Size(max = 20) String postalCode,
        @Size(max = 100) String country,
        @Size(max = 30) String phone) {
}
