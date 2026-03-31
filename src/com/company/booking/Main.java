package com.company.booking;

import com.company.booking.model.Role;
import com.company.booking.model.User;
import com.company.booking.presentation.AdminMenu;
import com.company.booking.presentation.ConsoleHelper;
import com.company.booking.presentation.EmployeeMenu;
import com.company.booking.presentation.SupportMenu;
import com.company.booking.service.AdminService;
import com.company.booking.service.AuthService;
import com.company.booking.service.BookingService;
import com.company.booking.service.ProfileService;
import com.company.booking.service.SupportService;
import com.company.booking.util.AppException;

import java.util.Scanner;

public class Main {
    // Điểm vào chương trình: hiển thị menu đăng ký/đăng nhập và điều hướng theo vai trò.
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ConsoleHelper helper = new ConsoleHelper(scanner);

        AuthService authService = new AuthService();
        AdminService adminService = new AdminService();
        BookingService bookingService = new BookingService();
        SupportService supportService = new SupportService();
        ProfileService profileService = new ProfileService();

        while (true) {
            printWelcome();
            try {
                int choice = helper.promptIntInRange("Chọn", 0, 2);
                if (choice == 1) {
                    registerEmployee(helper, authService);
                } else if (choice == 2) {
                    User loggedIn = login(helper, authService);
                    routeByRole(loggedIn, scanner, adminService, bookingService, supportService, profileService);
                } else {
                    System.out.println("Tạm biệt!");
                    break;
                }
            } catch (AppException ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Đã xảy ra lỗi hệ thống: " + ex.getMessage());
            }
        }
    }

    // Menu chung trước khi đăng nhập.
    private static void printWelcome() {
        System.out.println("===================================================");
        System.out.println("HỆ THỐNG QUẢN LÝ ĐẶT PHÒNG HỌP & DỊCH VỤ VĂN PHÒNG");
        System.out.println("1. Đăng ký (Employee)");
        System.out.println("2. Đăng nhập");
        System.out.println("0. Thoát");
    }

    // Đăng ký tài khoản Employee từ input console.
    private static void registerEmployee(ConsoleHelper helper, AuthService authService) {
        System.out.println("--- ĐĂNG KÝ NHÂN VIÊN ---");
        String username;
        while (true) {
            username = helper.promptNonBlank("Tên đăng nhập");
            if (!authService.isUsernameAvailable(username)) {
                System.out.println("Lỗi: Username đã tồn tại, vui lòng nhập username khác");
                continue;
            }
            break;
        }

        String password;
        while (true) {
            password = helper.promptNonBlank("Mật khẩu");
            if (!authService.isValidPasswordLength(password)) {
                System.out.println("Lỗi: Mật khẩu phải có ít nhất 6 ký tự");
                continue;
            }
            break;
        }

        String fullName = helper.promptNonBlank("Họ tên");
        String email = helper.promptEmail("Email");
        String department = helper.promptNonBlank("Phòng ban");
        String internalPhone = helper.promptPhone("Số điện thoại nội bộ");

        User user = authService.registerEmployee(username, password, fullName, email, department, internalPhone);
        System.out.println("Đăng ký thành công. Mã người dùng = " + user.getId());
    }

    // Đăng nhập và trả về thông tin user nếu hợp lệ.
    private static User login(ConsoleHelper helper, AuthService authService) {
        System.out.println("--- ĐĂNG NHẬP ---");
        String username = helper.promptNonBlank("Tên đăng nhập");
        String password = helper.promptNonBlank("Mật khẩu");

        User user = authService.login(username, password);
        System.out.println("Đăng nhập thành công. Xin chào " + user.getFullName() + " (" + user.getRole() + ")");
        return user;
    }

    // Mở menu phù hợp với quyền của tài khoản đăng nhập.
    private static void routeByRole(User user, Scanner scanner,
                                    AdminService adminService,
                                    BookingService bookingService,
                                    SupportService supportService,
                                    ProfileService profileService) {
        if (user.getRole() == Role.ADMIN) {
            new AdminMenu(adminService, user.getId(), scanner).run();
        } else if (user.getRole() == Role.SUPPORT) {
            new SupportMenu(supportService, user, scanner).run();
        } else if (user.getRole() == Role.EMPLOYEE) {
            new EmployeeMenu(bookingService, adminService, profileService, user, scanner).run();
        } else {
            throw new AppException("Role không được hỗ trợ");
        }
    }
}
