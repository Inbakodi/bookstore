package com.pageturner.bookstore.dto;

import java.util.List;

/** Customer profile returned to the UI. Never contains the password or its hash. */
public record UserDto(Long id, String name, String email, int giftPoints, List<AddressDto> addresses) {
}
