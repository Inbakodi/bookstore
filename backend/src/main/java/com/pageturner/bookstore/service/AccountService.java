package com.pageturner.bookstore.service;

import com.pageturner.bookstore.dto.AddressDto;
import com.pageturner.bookstore.dto.AddressRequest;
import com.pageturner.bookstore.dto.UserDto;
import com.pageturner.bookstore.entity.Address;
import com.pageturner.bookstore.entity.User;
import com.pageturner.bookstore.exception.ResourceNotFoundException;
import com.pageturner.bookstore.repository.AddressRepository;
import com.pageturner.bookstore.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Profile and address book of the signed-in customer. Every lookup is scoped to the caller's user id. */
@Service
@Transactional
public class AccountService {

    private static final String DEFAULT_LABEL = "Address";
    private static final String DEFAULT_COUNTRY = "USA";

    private final UserRepository users;
    private final AddressRepository addresses;

    public AccountService(UserRepository users, AddressRepository addresses) {
        this.users = users;
        this.addresses = addresses;
    }

    @Transactional(readOnly = true)
    public UserDto getProfile(Long userId) {
        return toDto(requireUser(userId));
    }

    @Transactional(readOnly = true)
    public List<AddressDto> listAddresses(Long userId) {
        return addresses.findByUserIdOrderByIdAsc(userId).stream().map(AccountService::toDto).toList();
    }

    public AddressDto addAddress(Long userId, AddressRequest req) {
        requireUser(userId);
        Address a = new Address(userId, label(req), req.fullName().trim(), req.line1().trim(), req.city().trim(),
                req.state().trim(), req.postalCode().trim(), country(req), blankToNull(req.phone()));
        return toDto(addresses.save(a));
    }

    public AddressDto updateAddress(Long userId, Long addressId, AddressRequest req) {
        Address a = requireAddress(userId, addressId);
        a.update(label(req), req.fullName().trim(), req.line1().trim(), req.city().trim(), req.state().trim(),
                req.postalCode().trim(), country(req), blankToNull(req.phone()));
        return toDto(a);
    }

    public void deleteAddress(Long userId, Long addressId) {
        addresses.delete(requireAddress(userId, addressId));
    }

    public UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getGiftPoints(),
                addresses.findByUserIdOrderByIdAsc(u.getId()).stream().map(AccountService::toDto).toList());
    }

    private User requireUser(Long userId) {
        return users.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private Address requireAddress(Long userId, Long addressId) {
        return addresses.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address " + addressId + " was not found."));
    }

    private static String label(AddressRequest r) {
        return r.label() == null || r.label().isBlank() ? DEFAULT_LABEL : r.label().trim();
    }

    private static String country(AddressRequest r) {
        return r.country() == null || r.country().isBlank() ? DEFAULT_COUNTRY : r.country().trim();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    static AddressDto toDto(Address a) {
        return new AddressDto(a.getId(), a.getLabel(), a.getFullName(), a.getLine1(), a.getCity(), a.getState(),
                a.getPostalCode(), a.getCountry(), a.getPhone());
    }
}
