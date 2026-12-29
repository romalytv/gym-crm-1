package com.gym.crm.rest;

import com.gym.crm.exception.AuthenticationException;
import com.gym.crm.exception.InvalidInputException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public record BasicAuthCredentials(String username, String password) {

    public static BasicAuthCredentials fromAuthorizationHeader(final String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Basic ", 0, 6)) {
            throw invalidCredentials();
        }
        final String decoded;
        try {
            decoded = new String(
                    Base64.getDecoder().decode(authorization.substring(6).trim()),
                    StandardCharsets.UTF_8);
        } catch (final IllegalArgumentException exception) {
            throw invalidCredentials();
        }
        final var separator = decoded.indexOf(':');
        if (separator <= 0 || separator == decoded.length() - 1) {
            throw invalidCredentials();
        }
        return new BasicAuthCredentials(decoded.substring(0, separator), decoded.substring(separator + 1));
    }

    public void requireUsername(final String requestedUsername) {
        if (requestedUsername == null || requestedUsername.isBlank()) {
            throw new InvalidInputException("username must not be blank");
        }
        if (!username.equals(requestedUsername)) {
            throw invalidCredentials();
        }
    }

    private static AuthenticationException invalidCredentials() {
        return new AuthenticationException("Invalid username or password");
    }
}
