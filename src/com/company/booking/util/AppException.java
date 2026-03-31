package com.company.booking.util;

/**
 * Exception nghiệp vụ dùng để hiển thị thông báo thân thiện trên console.
 */
public class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
