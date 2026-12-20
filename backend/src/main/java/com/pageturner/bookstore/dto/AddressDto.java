package com.pageturner.bookstore.dto;

public record AddressDto(Long id, String label, String fullName, String line1, String city, String state,
                         String postalCode, String country, String phone) {
}
