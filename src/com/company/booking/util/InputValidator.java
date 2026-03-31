package com.company.booking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class InputValidator {
    // Bộ hàm kiểm tra định dạng input dùng chung trong toàn hệ thống.
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    // Số điện thoại: chỉ cho phép chữ số, độ dài 3-15 ký tự.
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{3,15}$");
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private InputValidator() {
    }

    // Kiểm tra chuỗi rỗng/null.
    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // Kiểm tra email theo regex cơ bản.
    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    // Kiểm tra số điện thoại nội bộ.
    public static boolean isValidPhone(String phone) {
        return !isBlank(phone) && PHONE_PATTERN.matcher(phone).matches();
    }

    // Parse thời gian theo định dạng yyyy-MM-dd HH:mm.
    public static LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
        } catch (DateTimeParseException ex) {
            throw new AppException("Sai định dạng ngày giờ. Dùng định dạng: yyyy-MM-dd HH:mm");
        }
    }

    // Parse số nguyên dương, dùng cho các trường số lượng.
    public static int parsePositiveInt(String value, String fieldName) {
        try {
            int number = Integer.parseInt(value);
            if (number <= 0) {
                throw new AppException(fieldName + " phải lớn hơn 0");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new AppException(fieldName + " phải là số nguyên");
        }
    }
}
