package com.pageturner.bookstore.controller;

import com.pageturner.bookstore.dto.AddressDto;
import com.pageturner.bookstore.dto.AddressRequest;
import com.pageturner.bookstore.dto.UserDto;
import com.pageturner.bookstore.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@Tag(name = "Account", description = "The signed-in customer's profile and delivery addresses")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService account;

    public AccountController(AccountService account) {
        this.account = account;
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    @GetMapping
    @Operation(summary = "Current customer profile (name, email, gift points, addresses)")
    public UserDto me(@AuthenticationPrincipal Jwt jwt) {
        return account.getProfile(userId(jwt));
    }

    @GetMapping("/addresses")
    @Operation(summary = "List my delivery addresses")
    public List<AddressDto> addresses(@AuthenticationPrincipal Jwt jwt) {
        return account.listAddresses(userId(jwt));
    }

    @PostMapping("/addresses")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a delivery address")
    public AddressDto addAddress(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddressRequest request) {
        return account.addAddress(userId(jwt), request);
    }

    @PutMapping("/addresses/{id}")
    @Operation(summary = "Update one of my addresses", description = "404 if the address does not belong to you.")
    public AddressDto updateAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                    @Valid @RequestBody AddressRequest request) {
        return account.updateAddress(userId(jwt), id, request);
    }

    @DeleteMapping("/addresses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete one of my addresses", description = "404 if the address does not belong to you.")
    public void deleteAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        account.deleteAddress(userId(jwt), id);
    }
}
