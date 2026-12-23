package com.retail.loyality.security.request;

public record JwtRequest(String username, String password) {

    /** Keeps the password out of logs. */
    @Override
    public String toString() {
        return "JwtRequest[username=%s]".formatted(username);
    }
}
