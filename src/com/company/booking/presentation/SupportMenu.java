package com.company.booking.presentation;

import com.company.booking.model.Booking;
import com.company.booking.model.Notification;
import com.company.booking.model.PreparationStatus;
import com.company.booking.model.User;
import com.company.booking.service.NotificationService;
import com.company.booking.service.SupportService;
import com.company.booking.util.AppException;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class SupportMenu {
    // Menu cho Support Staff: xem công việc được giao và cập nhật tình trạng chuẩn bị.
    private final SupportService supportService;
    private final User loggedInUser;
    private final ConsoleHelper helper;
    private final NotificationService notificationService;

    public SupportMenu(SupportService supportService, User loggedInUser, Scanner scanner) {
        this.supportService = supportService;
        this.loggedInUser = loggedInUser;
        this.helper = new ConsoleHelper(scanner);
        this.notificationService = new NotificationService();
    }

    // Vòng lặp menu chính của Support Staff.
    public void run() {
        while (true) {
            helper.printLine();
            System.out.println("MENU NHÂN VIÊN HỖ TRỢ");
            System.out.println("1. Xem lịch được phân công");
            System.out.println("2. Cập nhật trạng thái chuẩn bị");
            System.out.println("3. Xem thông báo của tôi");
            System.out.println("0. Đăng xuất");

            try {
                int choice = helper.promptIntInRange("Chọn", 0, 3);
                switch (choice) {
                    case 1:
                        viewAssignedBookings();
                        break;
                    case 2:
                        updatePreparationStatus();
                        break;
                    case 3:
                        viewMyNotifications();
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ");
                }
            } catch (AppException ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Đã có lỗi hệ thống: " + ex.getMessage());
            }
        }
    }

    // Xem thông báo của support và đánh dấu đã đọc.
    private void viewMyNotifications() {
        List<Notification> notifications = notificationService.getMyNotifications(loggedInUser.getId());
        if (notifications.isEmpty()) {
            System.out.println("Bạn chưa có thông báo nào");
            return;
        }
        System.out.printf("%-5s %-16s %-10s %-60s%n", "Mã", "Thời gian", "Đã đọc", "Nội dung");
        for (Notification item : notifications) {
            System.out.printf("%-5d %-16s %-10s %-60s%n",
                    item.getId(), helper.formatDateTime(item.getCreatedAt()), item.isRead() ? "Rồi" : "Chưa", item.getMessage());
        }
        notificationService.markAllAsRead(loggedInUser.getId());
    }

    // Xem danh sách booking đã được admin phân công cho support đang đăng nhập.
    private void viewAssignedBookings() {
        System.out.println("1. Tất cả | 2. Theo ngày | 3. Chưa hoàn tất");
        int filterChoice = helper.promptIntInRange("Chọn bộ lọc", 1, 3);

        List<Booking> list;
        if (filterChoice == 1) {
            list = supportService.getAssignedBookings(loggedInUser.getId());
        } else if (filterChoice == 2) {
            String dateRaw = helper.promptNonBlank("Nhập ngày (yyyy-MM-dd)");
            LocalDate date;
            try {
                date = LocalDate.parse(dateRaw);
            } catch (Exception ex) {
                throw new AppException("Sai định dạng ngày, vui lòng dùng yyyy-MM-dd");
            }
            list = supportService.getAssignedBookingsByDate(loggedInUser.getId(), date);
        } else {
            list = supportService.getAssignedUnfinishedBookings(loggedInUser.getId());
        }

        if (list.isEmpty()) {
            System.out.println("Không có lịch họp nào được phân công");
            return;
        }

        System.out.printf("%-5s %-10s %-10s %-16s %-16s %-18s%n",
                "Mã", "Phòng", "NV", "Bắt đầu", "Kết thúc", "Trạng thái");
        for (Booking booking : list) {
            System.out.printf("%-5d %-10d %-10d %-16s %-16s %-18s%n",
                    booking.getId(),
                    booking.getRoomId(),
                    booking.getEmployeeId(),
                    helper.formatDateTime(booking.getStartTime()),
                    helper.formatDateTime(booking.getEndTime()),
                    booking.getPreparationStatus());
        }
    }

    // Chọn trạng thái chuẩn bị và gửi cập nhật cho booking.
    private void updatePreparationStatus() {
        List<Booking> assigned = supportService.getAssignedBookings(loggedInUser.getId());
        if (assigned.isEmpty()) {
            System.out.println("Không có booking nào được phân công để cập nhật");
            return;
        }

        System.out.printf("%-5s %-10s %-16s %-16s %-18s%n",
                "Mã", "Phòng", "Bắt đầu", "Kết thúc", "Trạng thái");
        for (Booking booking : assigned) {
            System.out.printf("%-5d %-10d %-16s %-16s %-18s%n",
                    booking.getId(),
                    booking.getRoomId(),
                    helper.formatDateTime(booking.getStartTime()),
                    helper.formatDateTime(booking.getEndTime()),
                    booking.getPreparationStatus());
        }

        int bookingId = promptAssignedBookingId(assigned);
        System.out.println("1. Đang chuẩn bị | 2. Sẵn sàng | 3. Thiếu thiết bị");
        int statusChoice = helper.promptIntInRange("Chọn", 1, 3);
        String note = helper.prompt("Ghi chú");

        if (statusChoice == 1) {
            supportService.updatePreparationStatus(bookingId, loggedInUser.getId(), PreparationStatus.PREPARING, note);
        } else if (statusChoice == 2) {
            supportService.updatePreparationStatus(bookingId, loggedInUser.getId(), PreparationStatus.READY, note);
        } else if (statusChoice == 3) {
            supportService.updatePreparationStatus(bookingId, loggedInUser.getId(), PreparationStatus.MISSING_EQUIPMENT, note);
        } else {
            throw new AppException("Trạng thái không hợp lệ");
        }
        System.out.println("Cập nhật trạng thái thành công");
    }

    // Bắt nhập lại đến khi booking id nằm trong danh sách đã được phân công.
    private int promptAssignedBookingId(List<Booking> assignedBookings) {
        while (true) {
            int bookingId = helper.promptInt("Nhập mã booking");
            for (Booking booking : assignedBookings) {
                if (booking.getId() == bookingId) {
                    return bookingId;
                }
            }
            System.out.println("Lỗi: Mã booking không nằm trong danh sách được phân công");
        }
    }
}
