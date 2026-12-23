package com.retail.loyality.config;

public final class Endpoints {

    public static final String AUTHENTICATE = "/authenticate";
    public static final String CUSTOMERS = "/api/v1/customer";
    public static final String CUSTOMER_BY_ID = "/{customerId}";
    public static final String CUSTOMER_ADDRESS = "/address/{customerId}";
    public static final String CUSTOMER_CONTACT = "/contact/{customerId}";

    private Endpoints() {
    }
}
