package com.retail.loyality.exception;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(long customerId) {
        super("Invalid Customer: no customer with id " + customerId);
    }
}
