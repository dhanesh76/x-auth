package dev.d76.authx.security.token;

public class InvalidTokenException extends RuntimeException {

    InvalidTokenException(String message) {
        super(message);
    }

    InvalidTokenException(String message, Throwable cause) {
        super(message, cause);
    }
}

