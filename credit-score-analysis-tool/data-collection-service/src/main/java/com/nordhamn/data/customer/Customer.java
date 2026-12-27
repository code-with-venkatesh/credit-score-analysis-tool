package com.nordhamn.data.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A customer of the bank. Customers never log in, only officers do. */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String personalNumber;
    private String fullName;

    protected Customer() {
    }

    public Long getId() { return id; }
    public String getPersonalNumber() { return personalNumber; }
    public String getFullName() { return fullName; }

    /** Only the last 2 characters are shown in an API response or a log. */
    public String getMaskedPersonalNumber() {
        int hidden = personalNumber.length() - 2;
        return "*".repeat(hidden) + personalNumber.substring(hidden);
    }
}
