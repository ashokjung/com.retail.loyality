package com.retail.loyality.models;

public record CustomerAddress(
        String addressLine1,
        String addressLine2,
        String addressLine3,
        String state,
        String country,
        String postalCode) {
}
