package com.company.booking.presentation;

import com.company.booking.util.AppException;
import com.company.booking.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Scanner;

public class ConsoleHelper {
    // Helper gom các thao tác nhập liệu dùng lại nhiều lần trong menu.
    private final Scanner scanner;

    public ConsoleHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    // In label và lấy chuỗi từ console.
    public String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    // Bắt buộc nhập không rỗng; sai sẽ báo ngay và yêu cầu nhập lại.
    public String promptNonBlank(String label) {
        while (true) {
            String value = prompt(label);
            if (!InputValidator.isBlank(value)) {
                return value;
            }
            System.out.println("Lỗi: " + label + " không được để trống");
        }
    }

    // Parse số nguyên; sai định dạng sẽ báo ngay và yêu cầu nhập lại.
    public int promptInt(String label) {
        while (true) {
            String value = prompt(label);
            if (InputValidator.isBlank(value)) {
                System.out.println("Lỗi: " + label + " không được để trống");
                continue;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Lỗi: " + label + " phải là số nguyên");
            }
        }
    }


    // Bắt buộc nằm trong khoảng cho trước.
    public int promptIntInRange(String label, int min, int max) {
        while (true) {
            int value = promptInt(label);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Lỗi: " + label + " phải trong khoảng " + min + " - " + max);
        }
    }

    // Bắt buộc là số nguyên dương (>0).
    public int promptPositiveInt(String label) {
        while (true) {
            int value = promptInt(label);
            if (value > 0) {
                return value;
            }
            System.out.println("Lỗi: " + label + " phải lớn hơn 0");
        }
    }

    // Bắt buộc là số nguyên không âm (>=0).
    public int promptNonNegativeInt(String label) {
        while (true) {
            int value = promptInt(label);
            if (value >= 0) {
                return value;
            }
            System.out.println("Lỗi: " + label + " không được âm");
        }
    }

    // Parse ngày giờ theo định dạng chuẩn; sai sẽ nhập lại ngay.
    public LocalDateTime promptDateTime(String label) {
        while (true) {
            String value = prompt(label);
            try {
                return InputValidator.parseDateTime(value);
            } catch (AppException ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            }
        }
    }

    // Parse số tiền không âm; sai sẽ nhập lại ngay.
    public BigDecimal promptNonNegativeBigDecimal(String label) {
        while (true) {
            String value = prompt(label);
            if (InputValidator.isBlank(value)) {
                System.out.println("Lỗi: " + label + " không được để trống");
                continue;
            }
            try {
                BigDecimal parsed = new BigDecimal(value);
                if (parsed.signum() < 0) {
                    System.out.println("Lỗi: " + label + " không được âm");
                    continue;
                }
                return parsed;
            } catch (NumberFormatException ex) {
                System.out.println("Lỗi: " + label + " không đúng định dạng số");
            }
        }
    }

    // Bắt buộc email hợp lệ theo validator hiện tại của hệ thống.
    public String promptEmail(String label) {
        while (true) {
            String value = promptNonBlank(label);
            if (InputValidator.isValidEmail(value)) {
                return value;
            }
            System.out.println("Lỗi: Email không hợp lệ");
        }
    }

    // Bắt buộc số điện thoại nội bộ hợp lệ theo validator hiện tại.
    public String promptPhone(String label) {
        while (true) {
            String value = promptNonBlank(label);
            if (InputValidator.isValidPhone(value)) {
                return value;
            }
            System.out.println("Lỗi: Số điện thoại không hợp lệ (chỉ chứa chữ số, từ 3 đến 15 ký tự)");
        }
    }

    // Chỉ cho phép SUPPORT hoặc ADMIN.
    public String promptRoleSupportOrAdmin(String label) {
        while (true) {
            String value = promptNonBlank(label).toUpperCase();
            if ("SUPPORT".equals(value) || "ADMIN".equals(value)) {
                return value;
            }
            System.out.println("Lỗi: Chỉ chấp nhận SUPPORT hoặc ADMIN");
        }
    }

    // In đường phân cách để giao diện dễ nhìn hơn.
    public void printLine() {
        System.out.println("---------------------------------------------------");
    }

    // Format LocalDateTime theo dạng có dấu cách giữa ngày và giờ.
    public String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return dateTime.format(InputValidator.DATE_TIME_FORMATTER);
    }
}
