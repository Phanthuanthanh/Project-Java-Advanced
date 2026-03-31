package com.company.booking.presentation;

import com.company.booking.model.*;
import com.company.booking.service.AdminService;
import com.company.booking.service.BookingService;
import com.company.booking.service.NotificationService;
import com.company.booking.service.ProfileService;
import com.company.booking.util.AppException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class EmployeeMenu {
    // Menu cho Employee: đặt phòng, quản lý lịch cá nhân và cập nhật hồ sơ.
    private final BookingService bookingService;
    private final AdminService adminService;
    private final ProfileService profileService;
    private final NotificationService notificationService;
    private final ConsoleHelper helper;
    private final User loggedInUser;

    public EmployeeMenu(BookingService bookingService, AdminService adminService,
                        ProfileService profileService, User loggedInUser, Scanner scanner) {
        this.bookingService = bookingService;
        this.adminService = adminService;
        this.profileService = profileService;
        this.notificationService = new NotificationService();
        this.loggedInUser = loggedInUser;
        this.helper = new ConsoleHelper(scanner);
    }

    // Vòng lặp menu chính của Employee.
    public void run() {
        while (true) {
            helper.printLine();
            System.out.println("MENU NHÂN VIÊN");
            System.out.println("1. Đặt phòng họp");
            System.out.println("2. Xem lịch của tôi");
            System.out.println("3. Hủy yêu cầu đặt phòng (PENDING)");
            System.out.println("4. Xem/Cập nhật hồ sơ");
            System.out.println("5. Xem thông báo của tôi");
            System.out.println("0. Đăng xuất");

            try {
                int choice = helper.promptIntInRange("Chọn", 0, 5);
                switch (choice) {
                    case 1:
                        createBooking();
                        break;
                    case 2:
                        viewMyBookings();
                        break;
                    case 3:
                        cancelBooking();
                        break;
                    case 4:
                        updateProfile();
                        break;
                    case 5:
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

    // Xem thông báo của nhân viên và đánh dấu đã đọc.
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

    // Tạo booking mới: chọn phòng, thời gian, thiết bị và dịch vụ.
    private void createBooking() {
        printRooms();
        int roomId = promptExistingActiveRoomId();

        LocalDateTime[] timeRange = promptValidTimeRange(roomId);
        LocalDateTime start = timeRange[0];
        LocalDateTime end = timeRange[1];

        int attendeeCount = promptAttendeeCountWithinRoomCapacity(roomId);

        String note = helper.prompt("Ghi chú");

        printEquipment();
        Map<Integer, Integer> equipmentRequests = promptEquipmentRequestMap(
                "Thiết bị (nhập id:số lượng , ví dụ 1:2,2:3,...; Enter để bỏ qua)"
        );

        printServices();
        Map<Integer, Integer> serviceRequests = promptServiceRequestMap(
                "Dịch vụ (nhập id, ví dụ 1,2,...; Enter để bỏ qua)"
        );

        int bookingId = bookingService.createBooking(
                loggedInUser.getId(),
                roomId,
                start,
                end,
                attendeeCount,
                equipmentRequests,
                serviceRequests,
                note
        );
        System.out.println("Tạo yêu cầu đặt phòng thành công, mã = " + bookingId + " (trạng thái PENDING)");
    }

    // Nhập start/end và báo lỗi ngay nếu quá khứ, sai thứ tự, hoặc trùng lịch phòng.
    private LocalDateTime[] promptValidTimeRange(int roomId) {
        while (true) {
            try {
                LocalDateTime start = helper.promptDateTime("Bắt đầu (yyyy-MM-dd HH:mm)");
                LocalDateTime end = helper.promptDateTime("Kết thúc (yyyy-MM-dd HH:mm)");
                bookingService.validateRoomTimeSlotOrThrow(roomId, start, end);
                return new LocalDateTime[]{start, end};
            } catch (AppException ex) {
                System.out.println("Lỗi: " + ex.getMessage());
                System.out.println("Vui lòng nhập lại khung giờ");
            }
        }
    }

    // Kiểm tra room id hợp lệ ngay tại bước nhập để báo lỗi tức thì.
    private int promptExistingActiveRoomId() {
        while (true) {
            int roomId = helper.promptInt("Nhập mã phòng");
            for (Room room : adminService.getAllRooms()) {
                if (room.getId() == roomId && room.isActive()) {
                    return roomId;
                }
            }
            System.out.println("Lỗi: Mã phòng không tồn tại hoặc không hoạt động, vui lòng nhập lại");
        }
    }

    // Bắt nhập số người hợp lệ ngay: >0 và không vượt sức chứa phòng đã chọn.
    private int promptAttendeeCountWithinRoomCapacity(int roomId) {
        int roomCapacity = -1;
        for (Room room : adminService.getAllRooms()) {
            if (room.getId() == roomId) {
                roomCapacity = room.getCapacity();
                break;
            }
        }
        if (roomCapacity <= 0) {
            throw new AppException("Không lấy được sức chứa phòng để kiểm tra");
        }

        while (true) {
            int attendeeCount = helper.promptPositiveInt("Số người tham gia");
            if (attendeeCount > roomCapacity) {
                System.out.println("Lỗi: Số người tham gia vượt quá sức chứa phòng (" + roomCapacity + ")");
                continue;
            }
            return attendeeCount;
        }
    }

    // Xem toàn bộ booking của tài khoản đang đăng nhập.
    private void viewMyBookings() {
        List<Booking> bookings = bookingService.getMyBookings(loggedInUser.getId());
        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có lịch họp nào");
            return;
        }

        System.out.printf("%-5s %-10s %-16s %-16s %-12s %-18s %-8s%n",
                "Mã", "Phòng", "Bắt đầu", "Kết thúc", "Trạng thái", "Chuẩn bị", "Hỗ trợ");
        for (Booking booking : bookings) {
            System.out.printf("%-5d %-10d %-16s %-16s %-12s %-18s %-8s%n",
                    booking.getId(),
                    booking.getRoomId(),
                    helper.formatDateTime(booking.getStartTime()),
                    helper.formatDateTime(booking.getEndTime()),
                    booking.getStatus(),
                    booking.getPreparationStatus(),
                    booking.getSupportStaffId() == null ? "-" : booking.getSupportStaffId());
        }
    }

    // Hủy booking khi booking vẫn ở trạng thái PENDING.
    private void cancelBooking() {
        List<Booking> myBookings = bookingService.getMyBookings(loggedInUser.getId());
        List<Booking> pendingBookings = new ArrayList<>();
        for (Booking booking : myBookings) {
            if (booking.getStatus() == BookingStatus.PENDING) {
                pendingBookings.add(booking);
            }
        }

        if (pendingBookings.isEmpty()) {
            System.out.println("Bạn không có booking nào ở trạng thái PENDING để hủy");
            return;
        }

        System.out.printf("%-5s %-10s %-16s %-16s %-12s%n",
                "Mã", "Phòng", "Bắt đầu", "Kết thúc", "Trạng thái");
        for (Booking booking : pendingBookings) {
            System.out.printf("%-5d %-10d %-16s %-16s %-12s%n",
                    booking.getId(),
                    booking.getRoomId(),
                    helper.formatDateTime(booking.getStartTime()),
                    helper.formatDateTime(booking.getEndTime()),
                    booking.getStatus());
        }

        int bookingId = helper.promptInt("Nhập mã booking cần hủy");
        boolean existsInPendingList = false;
        for (Booking booking : pendingBookings) {
            if (booking.getId() == bookingId) {
                existsInPendingList = true;
                break;
            }
        }
        if (!existsInPendingList) {
            throw new AppException("Mã booking không nằm trong danh sách PENDING của bạn");
        }
        bookingService.cancelPendingBooking(bookingId, loggedInUser.getId());
        System.out.println("Yêu cầu hủy booking đã được xử lý");
    }

    // Cập nhật thông tin hồ sơ cá nhân.
    private void updateProfile() {
        User latest = profileService.getById(loggedInUser.getId());
        System.out.println("Họ tên hiện tại: " + latest.getFullName());
        System.out.println("Email hiện tại: " + latest.getEmail());
        System.out.println("Phòng ban hiện tại: " + latest.getDepartment());
        System.out.println("Số nội bộ hiện tại: " + latest.getInternalPhone());

        latest.setFullName(helper.promptNonBlank("Họ tên mới"));
        latest.setEmail(helper.promptEmail("Email mới"));
        latest.setDepartment(helper.promptNonBlank("Phòng ban mới"));
        latest.setInternalPhone(helper.promptPhone("Số nội bộ mới"));
        profileService.updateProfile(latest);
        System.out.println("Cập nhật hồ sơ thành công");
    }

    // Nhập và validate ngay danh sách thiết bị mượn.
    private Map<Integer, Integer> promptEquipmentRequestMap(String label) {
        while (true) {
            try {
                Map<Integer, Integer> parsed = parseEquipmentRequestMap(helper.prompt(label));
                validateEquipmentRequestMap(parsed);
                return parsed;
            } catch (AppException ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            }
        }
    }

    // Nhập và validate ngay danh sách dịch vụ đi kèm.
    private Map<Integer, Integer> promptServiceRequestMap(String label) {
        while (true) {
            try {
                Map<Integer, Integer> parsed = parseServiceRequestMap(helper.prompt(label));
                validateServiceRequestMap(parsed);
                return parsed;
            } catch (AppException ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            }
        }
    }

    // Parse thiết bị: bắt buộc nhập id:số_lượng, nhiều mục cách nhau bởi dấu phẩy.
    private Map<Integer, Integer> parseEquipmentRequestMap(String rawInput) {
        Map<Integer, Integer> result = new HashMap<>();
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return result;
        }

        String[] tokens = rawInput.split(",");
        for (String token : tokens) {
            String[] pair = token.trim().split(":");
            if (pair.length != 2) {
                throw new AppException("Thiết bị phải nhập theo dạng id:số_lượng (ví dụ 1:2,3:1)");
            }
            int id;
            int qty;

            try {
                id = Integer.parseInt(pair[0].trim());
                qty = Integer.parseInt(pair[1].trim());
            } catch (NumberFormatException ex) {
                throw new AppException("ID và số lượng phải là số nguyên");
            }

            if (qty <= 0) {
                throw new AppException("Số lượng phải lớn hơn 0");
            }
            if (result.containsKey(id)) {
                throw new AppException("Mỗi mã chỉ được nhập một lần, vui lòng gộp số lượng");
            }
            result.put(id, qty);
        }
        return result;
    }

    // Parse dịch vụ: chỉ nhập id, mỗi id mặc định số lượng = 1.
    private Map<Integer, Integer> parseServiceRequestMap(String rawInput) {
        Map<Integer, Integer> result = new HashMap<>();
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return result;
        }

        String[] tokens = rawInput.split(",");
        for (String token : tokens) {
            String clean = token.trim();
            if (clean.contains(":")) {
                throw new AppException("Dịch vụ chỉ nhập id (ví dụ 1,3)");
            }

            int id;
            try {
                id = Integer.parseInt(clean);
            } catch (NumberFormatException ex) {
                throw new AppException("ID dịch vụ phải là số nguyên");
            }

            if (result.containsKey(id)) {
                throw new AppException("Mỗi mã dịch vụ chỉ được nhập một lần");
            }
            result.put(id, 1);
        }
        return result;
    }

    // Kiểm tra ngay ID thiết bị có tồn tại và số lượng mượn có vượt khả dụng không.
    private void validateEquipmentRequestMap(Map<Integer, Integer> requests) {
        List<Equipment> equipments = adminService.getAllEquipment();
        for (Map.Entry<Integer, Integer> entry : requests.entrySet()) {
            Equipment matched = null;
            for (Equipment equipment : equipments) {
                if (equipment.getId() == entry.getKey()) {
                    matched = equipment;
                    break;
                }
            }
            if (matched == null) {
                throw new AppException("Mã thiết bị " + entry.getKey() + " không tồn tại");
            }
            if (entry.getValue() > matched.getAvailableQuantity()) {
                throw new AppException("Thiết bị " + matched.getName() + " không đủ số lượng khả dụng");
            }
        }
    }

    // Kiểm tra ngay ID dịch vụ có tồn tại và đang hoạt động.
    private void validateServiceRequestMap(Map<Integer, Integer> requests) {
        List<ServiceItem> services = adminService.getAllServices();
        for (Map.Entry<Integer, Integer> entry : requests.entrySet()) {
            ServiceItem matched = null;
            for (ServiceItem item : services) {
                if (item.getId() == entry.getKey()) {
                    matched = item;
                    break;
                }
            }
            if (matched == null) {
                throw new AppException("Mã dịch vụ " + entry.getKey() + " không tồn tại");
            }
            if (!matched.isActive()) {
                throw new AppException("Dịch vụ " + matched.getName() + " đang tạm ngưng");
            }
        }
    }

    // In danh sách phòng đang hoạt động để nhân viên chọn.
    private void printRooms() {
        System.out.printf("%-5s %-24s %-12s %-20s%n", "Mã", "Tên", "Sức chứa", "Vị trí");
        for (Room room : adminService.getAllRooms()) {
            if (room.isActive()) {
                System.out.printf("%-5d %-24s %-12d %-20s%n", room.getId(), room.getName(), room.getCapacity(), room.getLocation());
            }
        }
    }

    // In danh sách thiết bị dùng chung.
    private void printEquipment() {
        System.out.printf("%-5s %-24s %-12s %-18s%n", "Mã", "Tên", "Khả dụng", "Tình trạng");
        for (Equipment equipment : adminService.getAllEquipment()) {
            System.out.printf("%-5d %-24s %-12d %-18s%n",
                    equipment.getId(), equipment.getName(), equipment.getAvailableQuantity(), equipment.getStatus());
        }
    }

    // In danh sách dịch vụ đang hoạt động.
    private void printServices() {
        System.out.printf("%-5s %-24s %-12s%n", "Mã", "Tên", "Đơn giá");
        for (ServiceItem item : adminService.getAllServices()) {
            if (item.isActive()) {
                System.out.printf("%-5d %-24s %-12s%n", item.getId(), item.getName(), item.getUnitPrice());
            }
        }
    }
}
