package com.retail.loyality.response;

public record CustomerResponse(String status, String message, long customerId) {

    public static CustomerResponse success(String message, long customerId) {
        return new CustomerResponse("success", message, customerId);
    }
}
