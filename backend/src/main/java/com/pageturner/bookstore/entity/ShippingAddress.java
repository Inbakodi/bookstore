package com.pageturner.bookstore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Delivery address copied onto the order, so history stays correct if the address book changes. */
@Embeddable
public class ShippingAddress {

    @Column(name = "ship_label")
    private String label;

    @Column(name = "ship_full_name")
    private String fullName;

    @Column(name = "ship_line1")
    private String line1;

    @Column(name = "ship_city")
    private String city;

    @Column(name = "ship_state")
    private String state;

    @Column(name = "ship_postal_code")
    private String postalCode;

    @Column(name = "ship_country")
    private String country;

    @Column(name = "ship_phone")
    private String phone;

    protected ShippingAddress() {
        // for JPA
    }

    public static ShippingAddress from(Address a) {
        ShippingAddress s = new ShippingAddress();
        s.label = a.getLabel();
        s.fullName = a.getFullName();
        s.line1 = a.getLine1();
        s.city = a.getCity();
        s.state = a.getState();
        s.postalCode = a.getPostalCode();
        s.country = a.getCountry();
        s.phone = a.getPhone();
        return s;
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
