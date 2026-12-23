package com.retail.loyality.response;

public record ApiError(String status, String message) {

    public static ApiError failure(String message) {
        return new ApiError("failure", message);
    }
}
