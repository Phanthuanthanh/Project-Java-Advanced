package com.company.booking.presentation;

import com.company.booking.model.*;
import com.company.booking.service.AdminService;
import com.company.booking.service.NotificationService;
import com.company.booking.service.ReportingService;
import com.company.booking.util.AppException;

import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {
    // Menu console cho Admin: quản lý tài nguyên và duyệt booking.
    private final AdminService adminService;
    private final ConsoleHelper helper;
    private final NotificationService notificationService;
    private final ReportingService reportingService;
    private final int adminUserId;

    public AdminMenu(AdminService adminService, int adminUserId, Scanner scanner) {
        this.adminService = adminService;
        this.helper = new ConsoleHelper(scanner);
        this.notificationService = new NotificationService();
        this.reportingService = new ReportingService();
        this.adminUserId = adminUserId;
    }

    // Vòng lặp menu chính của Admin.
    public void run() {
        while (true) {
            helper.printLine();
            System.out.println("MENU QUẢN TRỊ");
            System.out.println("1. Quản lý phòng họp");
            System.out.println("2. Quản lý thiết bị");
            System.out.println("3. Quản lý dịch vụ");
            System.out.println("4. Duyệt/Từ chối booking");
            System.out.println("5. Tạo tài khoản hỗ trợ/quản trị");
            System.out.println("6. Báo cáo chi phí & phân tích sử dụng phòng");
            System.out.println("7. Xem thông báo của tôi");
            System.out.println("0. Đăng xuất");

            try {
                int choice = helper.promptIntInRange("Chọn", 0, 7);
                switch (choice) {
                    case 1:
                        manageRooms();
                        break;
                    case 2:
                        manageEquipment();
                        break;
                    case 3:
                        createService();
                        break;
                    case 4:
                        handlePendingBookings();
                        break;
                    case 5:
                        createStaffAccount();
                        break;
                    case 6:
                        showReportingMenu();
                        break;
                    case 7:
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

    // Menu con cho tính năng báo cáo chi phí và phân tích sử dụng phòng.
    private void showReportingMenu() {
        YearMonth currentPeriod = reportingService.parseYearMonth(helper.promptNonBlank("Nhập tháng/năm (MM/yyyy)"));
        while (true) {
            printReportingOptions();
            int action = helper.promptIntInRange("Chọn", 1, 5);
            dispatchReport(currentPeriod, action);
            if (!askContinueReporting()) {
                return;
            }
            if (askChangeReportingPeriod()) {
                currentPeriod = reportingService.parseYearMonth(helper.promptNonBlank("Nhập tháng/năm (MM/yyyy)"));
            }
            System.out.println();
        }
    }

    private void printReportingOptions() {
        System.out.println("1. Báo cáo chi phí theo phòng ban");
        System.out.println("2. Chi tiết chi phí theo booking");
        System.out.println("3. Phân tích sử dụng theo giờ");
        System.out.println("4. Phân tích sử dụng theo ngày");
        System.out.println("5. Phân tích theo phòng (nhiều nhất/ít nhất)");
    }

    private void dispatchReport(YearMonth ym, int action) {
        if (action == 1) {
            printDepartmentCostReport(ym);
        } else if (action == 2) {
            printBookingCostDetails(ym);
        } else if (action == 3) {
            printUsageByHour(ym);
        } else if (action == 4) {
            printUsageByDay(ym);
        } else {
            printUsageByRoom(ym);
        }
    }

    // Hỏi người dùng có muốn xem tiếp báo cáo khác không.
    private boolean askContinueReporting() {
        System.out.println("Bạn có muốn xem báo cáo khác không?");
        System.out.println("1. Có | 0. Không");
        int choice = helper.promptIntInRange("Chọn", 0, 1);
        return choice == 1;
    }

    // Hỏi người dùng có muốn đổi tháng/năm báo cáo không?
    private boolean askChangeReportingPeriod() {
        System.out.println("Bạn có muốn đổi tháng/năm báo cáo không?");
        System.out.println("1. Có | 0. Không");
        int choice = helper.promptIntInRange("Chọn", 0, 1);
        return choice == 1;
    }

    // In báo cáo chi phí tổng hợp theo phòng ban.
    private void printDepartmentCostReport(YearMonth ym) {
        List<DepartmentCostReportRow> rows = reportingService.getDepartmentCostReport(ym);
        if (rows.isEmpty()) {
            System.out.println("Không có dữ liệu chi phí trong kỳ đã chọn");
            return;
        }
        System.out.printf("%-25s %-12s %-15s%n", "Phòng ban", "Số cuộc họp", "Tổng chi phí");
        for (DepartmentCostReportRow row : rows) {
            System.out.printf("%-25s %-12d %-15s%n", row.getDepartment(), row.getMeetingCount(), row.getTotalCost());
        }
    }

    // In báo cáo chi tiết chi phí của từng booking.
    private void printBookingCostDetails(YearMonth ym) {
        List<BookingCostDetailRow> rows = reportingService.getBookingCostDetails(ym);
        if (rows.isEmpty()) {
            System.out.println("Không có booking nào trong kỳ đã chọn");
            return;
        }
        System.out.printf("%-5s %-12s %-18s %-16s %-16s %-30s %-12s%n",
                "Mã", "Phòng", "Nhân viên", "Bắt đầu", "Kết thúc", "Dịch vụ", "Thành tiền");
        for (BookingCostDetailRow row : rows) {
            System.out.printf("%-5d %-12s %-18s %-16s %-16s %-30s %-12s%n",
                    row.getBookingId(),
                    row.getRoomName(),
                    row.getEmployeeUsername(),
                    helper.formatDateTime(row.getStartTime()),
                    helper.formatDateTime(row.getEndTime()),
                    row.getServicesText(),
                    row.getTotalCost());
        }
    }

    // In thống kê tần suất theo giờ.
    private void printUsageByHour(YearMonth ym) {
        List<RoomUsageHourRow> rows = reportingService.getUsageByHour(ym);
        if (rows.isEmpty()) {
            System.out.println("Không có dữ liệu sử dụng theo giờ trong kỳ đã chọn");
            return;
        }
        System.out.printf("%-10s %-10s%n", "Khung giờ", "Số lượt");
        for (RoomUsageHourRow row : rows) {
            String slot = String.format("%02d:00", row.getHour());
            System.out.printf("%-10s %-10d%n", slot, row.getUsageCount());
        }
    }

    // In thống kê tần suất theo ngày trong tháng.
    private void printUsageByDay(YearMonth ym) {
        List<RoomUsageDayRow> rows = reportingService.getUsageByDay(ym);
        if (rows.isEmpty()) {
            System.out.println("Không có dữ liệu sử dụng theo ngày trong kỳ đã chọn");
            return;
        }
        System.out.printf("%-10s %-10s%n", "Ngày", "Số lượt");
        for (RoomUsageDayRow row : rows) {
            System.out.printf("%-10d %-10d%n", row.getDayOfMonth(), row.getUsageCount());
        }
    }

    // In thống kê theo phòng và chỉ ra phòng nhiều nhất/ít nhất.
    private void printUsageByRoom(YearMonth ym) {
        List<RoomUsageRoomRow> rows = reportingService.getUsageByRoom(ym);
        if (rows.isEmpty()) {
            System.out.println("Không có dữ liệu sử dụng theo phòng trong kỳ đã chọn");
            return;
        }
        System.out.printf("%-5s %-20s %-10s%n", "Mã", "Tên phòng", "Số lượt");
        for (RoomUsageRoomRow row : rows) {
            System.out.printf("%-5d %-20s %-10d%n", row.getRoomId(), row.getRoomName(), row.getUsageCount());
        }

        RoomUsageRoomRow mostUsed = rows.get(0);
        RoomUsageRoomRow leastUsed = rows.get(rows.size() - 1);
        System.out.println("Phòng dùng nhiều nhất: " + mostUsed.getRoomName() + " (" + mostUsed.getUsageCount() + " lượt)");
        System.out.println("Phòng dùng ít nhất: " + leastUsed.getRoomName() + " (" + leastUsed.getUsageCount() + " lượt)");
    }

    // Xem thông báo và đánh dấu đã đọc.
    private void viewMyNotifications() {
        List<Notification> notifications = notificationService.getMyNotifications(adminUserId);
        if (notifications.isEmpty()) {
            System.out.println("Bạn chưa có thông báo nào");
            return;
        }
        System.out.printf("%-5s %-16s %-10s %-60s%n", "Mã", "Thời gian", "Đã đọc", "Nội dung");
        for (Notification item : notifications) {
            System.out.printf("%-5d %-16s %-10s %-60s%n",
                    item.getId(), helper.formatDateTime(item.getCreatedAt()), item.isRead() ? "Rồi" : "Chưa", item.getMessage());
        }
        notificationService.markAllAsRead(adminUserId);
    }

    // Nhóm chức năng CRUD phòng họp.
    private void manageRooms() {
        System.out.println("1. Thêm phòng | 2. Sửa phòng | 3. Xóa phòng | 4. Xem danh sách");
        int action = helper.promptIntInRange("Chọn", 1, 4);
        if (action == 1) {
            int id = adminService.createRoom(
                    helper.promptNonBlank("Tên phòng"),
                    helper.promptPositiveInt("Sức chứa"),
                    helper.promptNonBlank("Vị trí"),
                    helper.prompt("Thiết bị cố định")
            );
            System.out.println("Tạo phòng thành công, mã = " + id);
        } else if (action == 2) {
            List<Room> rooms = adminService.getAllRooms();
            if (rooms.isEmpty()) {
                System.out.println("Chưa có phòng nào để sửa");
                return;
            }
            // Hiển thị danh sách phòng trước khi nhập ID cần sửa.
            printRoomsTable(rooms);
            int id = promptExistingRoomId(rooms, "Nhập room id");

            Room room = new Room();
            room.setId(id);
            room.setName(helper.promptNonBlank("Tên phòng"));
            room.setCapacity(helper.promptPositiveInt("Sức chứa"));
            room.setLocation(helper.promptNonBlank("Vị trí"));
            room.setFixedEquipment(helper.prompt("Thiết bị cố định"));
            room.setActive(true);
            adminService.updateRoom(room);
            System.out.println("Cập nhật phòng thành công");
        } else if (action == 3) {
            List<Room> rooms = adminService.getAllRooms();
            if (rooms.isEmpty()) {
                System.out.println("Chưa có phòng nào để xóa");
                return;
            }
            // Hiển thị danh sách phòng trước khi nhập ID cần xóa.
            printRoomsTable(rooms);
            int id = promptExistingRoomId(rooms, "Nhập room id");
            adminService.deleteRoom(id);
            System.out.println("Xóa phòng thành công");
        } else if (action == 4) {
            printRoomsTable(adminService.getAllRooms());
        }
    }

    // Nhóm chức năng CRUD thiết bị dùng chung.
    private void manageEquipment() {
        System.out.println("1. Thêm thiết bị | 2. Sửa thiết bị | 3. Xóa thiết bị | 4. Xem danh sách");
        int action = helper.promptIntInRange("Chọn", 1, 4);
        if (action == 1) {
            int total = helper.promptPositiveInt("Tổng số lượng");
            int id = adminService.createEquipment(
                    helper.promptNonBlank("Tên thiết bị"),
                    total,
                    helper.promptIntInRange("Số lượng khả dụng", 0, total),
                    helper.promptNonBlank("Tình trạng")
            );
            System.out.println("Tạo thiết bị thành công, mã = " + id);
        } else if (action == 2) {
            List<Equipment> equipments = adminService.getAllEquipment();
            if (equipments.isEmpty()) {
                System.out.println("Chưa có thiết bị nào để sửa");
                return;
            }
            // Hiển thị danh sách thiết bị trước khi nhập ID cần sửa.
            printEquipmentTable(equipments);

            int equipmentId = promptExistingEquipmentId(equipments, "Nhập equipment id");
            int total = helper.promptPositiveInt("Tổng số lượng");

            Equipment equipment = new Equipment();
            equipment.setId(equipmentId);
            equipment.setName(helper.promptNonBlank("Tên thiết bị"));
            equipment.setTotalQuantity(total);
            equipment.setAvailableQuantity(helper.promptIntInRange("Số lượng khả dụng", 0, total));
            equipment.setStatus(helper.promptNonBlank("Tình trạng"));
            adminService.updateEquipment(equipment);
            System.out.println("Cập nhật thiết bị thành công");
        } else if (action == 3) {
            List<Equipment> equipments = adminService.getAllEquipment();
            if (equipments.isEmpty()) {
                System.out.println("Chưa có thiết bị nào để xóa");
                return;
            }
            // Hiển thị danh sách thiết bị trước khi nhập ID cần xóa.
            printEquipmentTable(equipments);
            int id = promptExistingEquipmentId(equipments, "Nhập equipment id");
            adminService.deleteEquipment(id);
            System.out.println("Xóa thiết bị thành công");
        } else if (action == 4) {
            printEquipmentTable(adminService.getAllEquipment());
        }
    }

    // Tạo dịch vụ và hiển thị danh sách dịch vụ hiện có.
    private void createService() {
        int id = adminService.createService(
                helper.promptNonBlank("Tên dịch vụ"),
                helper.promptNonNegativeBigDecimal("Đơn giá")
        );
        System.out.println("Tạo dịch vụ thành công, mã = " + id);

        List<ServiceItem> services = adminService.getAllServices();
        System.out.printf("%-5s %-20s %-12s%n", "Mã", "Tên", "Đơn giá");
        for (ServiceItem service : services) {
            System.out.printf("%-5d %-20s %-12s%n", service.getId(), service.getName(), service.getUnitPrice());
        }
    }

    // Duyệt/từ chối booking PENDING và phân công support khi duyệt.
    private void handlePendingBookings() {
        List<Booking> bookings = adminService.getPendingBookings();
        if (bookings.isEmpty()) {
            System.out.println("Không có booking đang chờ duyệt");
            return;
        }

        System.out.printf("%-5s %-10s %-10s %-16s %-16s %-8s%n", "Mã", "Phòng", "NV", "Bắt đầu", "Kết thúc", "Người");
        for (Booking booking : bookings) {
            System.out.printf("%-5d %-10d %-10d %-16s %-16s %-8d%n",
                    booking.getId(),
                    booking.getRoomId(),
                    booking.getEmployeeId(),
                    helper.formatDateTime(booking.getStartTime()),
                    helper.formatDateTime(booking.getEndTime()),
                    booking.getAttendeeCount());
        }

        int bookingId = helper.promptInt("Nhập booking id cần xử lý");
        // Kiểm tra ID phải nằm trong danh sách PENDING vừa hiển thị.
        boolean existsInPendingList = false;
        for (Booking booking : bookings) {
            if (booking.getId() == bookingId) {
                existsInPendingList = true;
                break;
            }
        }
        if (!existsInPendingList) {
            throw new AppException("Mã booking không tồn tại trong danh sách chờ duyệt");
        }

        System.out.println("1. Duyệt | 2. Từ chối");
        int action = helper.promptIntInRange("Chọn", 1, 2);
        String note = helper.prompt("Ghi chú");

        if (action == 1) {
            List<User> supportUsers = adminService.getSupportStaffList();
            if (supportUsers.isEmpty()) {
                throw new AppException("Chưa có nhân viên hỗ trợ nào");
            }
            System.out.printf("%-5s %-24s %-24s%n", "Mã", "Họ tên", "Phòng ban");
            for (User user : supportUsers) {
                System.out.printf("%-5d %-24s %-24s%n", user.getId(), user.getFullName(), user.getDepartment());
            }
            int supportId = helper.promptInt("Nhập mã nhân viên hỗ trợ");
            adminService.approveBooking(bookingId, supportId, note, adminUserId);
            System.out.println("Duyệt booking thành công");
        } else if (action == 2) {
            adminService.rejectBooking(bookingId, note, adminUserId);
            System.out.println("Từ chối booking thành công");
        }
    }

    // Tạo tài khoản vai trò SUPPORT hoặc ADMIN.
    private void createStaffAccount() {
        String roleText = helper.promptRoleSupportOrAdmin("Vai trò (SUPPORT/ADMIN)");
        Role role = Role.valueOf(roleText.toUpperCase());

        String username;
        while (true) {
            username = helper.promptNonBlank("Tên đăng nhập");
            if (!adminService.isUsernameAvailable(username)) {
                System.out.println("Lỗi: Tên đăng nhập đã tồn tại, vui lòng nhập tên khác");
                continue;
            }
            break;
        }

        String password;
        while (true) {
            password = helper.promptNonBlank("Mật khẩu");
            if (!adminService.isValidPasswordLength(password)) {
                System.out.println("Lỗi: Mật khẩu phải có ít nhất 6 ký tự");
                continue;
            }
            break;
        }

        User user = adminService.createSupportAccount(
                username,
                password,
                helper.promptNonBlank("Họ tên"),
                helper.promptEmail("Email"),
                helper.promptNonBlank("Phòng ban"),
                helper.promptPhone("Số điện thoại nội bộ"),
                role
        );
        System.out.println("Tạo tài khoản thành công, mã = " + user.getId());
    }

    // In bảng danh sách phòng dùng chung cho cả xem và sửa.
    private void printRoomsTable(List<Room> rooms) {
        System.out.printf("%-5s %-24s %-12s %-20s %-10s%n", "Mã", "Tên", "Sức chứa", "Vị trí", "Hoạt động");
        for (Room room : rooms) {
            System.out.printf("%-5d %-24s %-12d %-20s %-10s%n",
                    room.getId(), room.getName(), room.getCapacity(), room.getLocation(), room.isActive());
        }
    }

    // In bảng danh sách thiết bị dùng chung cho cả xem và sửa.
    private void printEquipmentTable(List<Equipment> list) {
        System.out.printf("%-5s %-24s %-12s %-12s %-18s%n", "Mã", "Tên", "Tổng", "Khả dụng", "Tình trạng");
        for (Equipment item : list) {
            System.out.printf("%-5d %-24s %-12d %-12d %-18s%n",
                    item.getId(), item.getName(), item.getTotalQuantity(), item.getAvailableQuantity(), item.getStatus());
        }
    }


    // Bắt nhập lại đến khi room id nằm trong danh sách hiện có.
    private int promptExistingRoomId(List<Room> rooms, String label) {
        while (true) {
            int id = helper.promptInt(label);
            for (Room room : rooms) {
                if (room.getId() == id) {
                    return id;
                }
            }
            System.out.println("Lỗi: Mã phòng không tồn tại, vui lòng nhập lại");
        }
    }

    // Bắt nhập lại đến khi equipment id nằm trong danh sách hiện có.
    private int promptExistingEquipmentId(List<Equipment> equipments, String label) {
        while (true) {
            int id = helper.promptInt(label);
            for (Equipment equipment : equipments) {
                if (equipment.getId() == id) {
                    return id;
                }
            }
            System.out.println("Lỗi: Mã thiết bị không tồn tại, vui lòng nhập lại");
        }
    }


}
