package dev.d76.otp.exception;

import dev.d76.spring.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum OtpErrorCode implements ErrorCode {

    OTP_EXPIRED(HttpStatus.GONE, "OTP has expired. Please request a new one."),
    INVALID_OTP(HttpStatus.BAD_REQUEST, "OTP is incorrect.");

    private final HttpStatus status;
    private final String message;

    OtpErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    @Override
    public int getHttpStatus() { return status.value(); }

    @Override
    public String defaultMessage() { return message; }
}