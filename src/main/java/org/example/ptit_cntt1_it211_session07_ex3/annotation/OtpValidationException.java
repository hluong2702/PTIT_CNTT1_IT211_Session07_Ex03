package org.example.ptit_cntt1_it211_session07_ex3.annotation;

public class OtpValidationException extends RuntimeException {
    private final OtpErrorType errorType;

    public OtpValidationException(String message, OtpErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public OtpErrorType getErrorType() {
        return errorType;
    }

    public enum OtpErrorType {
        MISSING,
        INVALID
    }
}
