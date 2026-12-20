package com.pageturner.bookstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    private String label;

    @Column(name = "full_name")
    private String fullName;

    private String line1;

    private String city;

    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    private String country;

    private String phone;

    protected Address() {
        // for JPA
    }

    public Address(Long userId, String label, String fullName, String line1, String city, String state,
                   String postalCode, String country, String phone) {
        this.userId = userId;
        update(label, fullName, line1, city, state, postalCode, country, phone);
    }

    public void update(String label, String fullName, String line1, String city, String state,
                       String postalCode, String country, String phone) {
        this.label = label;
        this.fullName = fullName;
        this.line1 = line1;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getLabel() {
        return label;
    }

    public String getFullName() {
        return fullName;
    }

    public String getLine1() {
        return line1;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    public String getPhone() {
        return phone;
    }
}
