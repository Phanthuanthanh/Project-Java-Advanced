# Tổng quan tệp & luồng chạy

## 1. Nhóm tệp chính

### 1.1 Entry point
- `src/com/company/booking/Main.java`: Khởi động ứng dụng console, tạo `ConsoleHelper`, gọi `DatabaseInitializer.ensureNotificationsTable()` và điều hướng người dùng đến menu phù hợp (Admin/Employee/Support) sau khi đăng nhập.

### 1.2 Tầng giao diện dòng lệnh (presentation)
- `presentation/ConsoleHelper.java`: Tiện ích nhập liệu (số, chuỗi, email, ngày giờ…) và in định dạng.
- `presentation/AdminMenu.java`: Menu dành cho Admin (quản lý phòng/thiết bị/dịch vụ, duyệt booking, xem báo cáo/thông báo, tạo tài khoản Support/Admin).
- `presentation/EmployeeMenu.java`: Menu Employee (đặt phòng, xem/hủy lịch, cập nhật hồ sơ, xem thông báo).
- `presentation/SupportMenu.java`: Menu Support (xem booking được giao, cập nhật trạng thái chuẩn bị, xem thông báo).

### 1.3 Tầng nghiệp vụ (service)
- `service/AuthService.java`: Đăng ký/đăng nhập, kiểm tra username/password.
- `service/BookingService.java`: Tạo/hủy booking; kiểm tra trùng lịch; gửi thông báo cho Employee.
- `service/AdminService.java`: CRUD phòng/thiết bị/dịch vụ; duyệt/từ chối booking; tạo tài khoản Support/Admin; gửi thông báo cho Employee & Support.
- `service/SupportService.java`: Xử lý lịch được phân công và cập nhật trạng thái chuẩn bị (READY/PREPARING…).
- `service/ProfileService.java`: Lấy/cập nhật hồ sơ người dùng.
- `service/NotificationService.java`: Validate nội dung, lưu thông báo qua DAO và ghi log cảnh báo khi lỗi.
- `service/ReportingService.java`: Parse input tháng/năm và gọi `ReportingDao` để lấy báo cáo chi phí & thống kê sử dụng phòng.

### 1.4 Tầng truy cập dữ liệu (dao)
- `dao/BookingDao.java`: Giao dịch tạo booking + chi tiết, kiểm tra trùng lịch, cập nhật trạng thái duyệt/chuẩn bị, truy vấn theo employee/support.
- `dao/RoomDao.java`, `dao/EquipmentDao.java`, `dao/ServiceItemDao.java`, `dao/UserDao.java`: CRUD cho từng bảng tương ứng.
- `dao/NotificationDao.java`: Insert/thao tác bảng `notifications`, đánh dấu đã đọc.
- `dao/ReportingDao.java`: Truy vấn tổng hợp cho báo cáo chi phí và phân tích sử dụng phòng.

### 1.5 Mô hình dữ liệu (model)
- `model/*.java`: Các entity (`Booking`, `Room`, `Equipment`, `ServiceItem`, `Notification`, `User`, `BookingDetail`, …) và enum (`BookingStatus`, `PreparationStatus`, `Role`). Được DAO map dữ liệu và service sử dụng.

### 1.6 Tiện ích chung (util)
- `util/JDBCConnection.java`: Tạo kết nối MySQL (hard-code URL/user/password).
- `util/AppException.java`: Runtime exception cho lỗi nghiệp vụ/thao tác DB.
- `util/InputValidator.java`: Kiểm tra chuỗi rỗng, email, điện thoại, parse ngày giờ.
- `util/PasswordHash.java`: Hash/verify mật khẩu (SHA-256 + salt).
- `util/NotificationLogger.java`: Ghi log thông báo ra console + `logs/app.log`.
- `util/DatabaseInitializer.java`: Đảm bảo bảng/index `notifications` tồn tại trước khi app chạy.

### 1.7 Tệp hỗ trợ khác
- `db/schema.sql`: Script tạo toàn bộ schema `booking` (users, rooms, equipments, services, bookings, booking_details, notifications) và seed admin.
- `logs/app.log`: Nhật ký runtime (do `NotificationLogger` ghi). Hiện lưu lịch sử tạo booking và lỗi thông báo khi thiếu bảng.
- `KICH_BAN_DEMO.md`: Kịch bản demo end-to-end cho 3 vai trò.
- `.idea/`, `Project.iml`, `out/production/Project`: Metadata + output IDE (không thuộc runtime chính).

## 2. Luồng chạy chính
1. **Khởi động**: `Main.main()` tạo `Scanner`, `ConsoleHelper`, chạy `DatabaseInitializer.ensureNotificationsTable()` để tạo bảng `notifications` nếu thiếu.
2. **Đăng ký/đăng nhập**: Người dùng chọn trên menu chính.
   - Đăng ký dùng `AuthService.registerEmployee()` → `UserDao.create()` để lưu user mới.
   - Đăng nhập dùng `AuthService.login()` kiểm tra hash mật khẩu.
3. **Điều hướng vai trò**: `routeByRole()` tạo menu tương ứng.
   - **EmployeeMenu**: Khi đặt phòng, gọi `BookingService.createBooking()` → validate (`BookingDao.hasRoomConflict`) → `BookingDao.createBooking()` (transaction insert bookings + booking_details) → ghi log + `NotificationService.pushToUser()` (insert `notifications`, log message). Hủy booking gọi `BookingService.cancelPendingBooking()` → `BookingDao.cancelPendingByEmployee()`.
   - **AdminMenu**: CRUD tài nguyên thông qua `AdminService` (tương ứng `RoomDao`, `EquipmentDao`, `ServiceItemDao`). Duyệt/từ chối booking dùng `AdminService.approveBooking()/rejectBooking()` → `BookingDao.updateApproval()` → gửi thông báo cho Employee và Support. Báo cáo gọi `ReportingService` → `ReportingDao`.
   - **SupportMenu**: Lấy việc được giao bằng `SupportService.getAssignedBookings()` → `BookingDao.findBySupportStaffId()`. Khi cập nhật chuẩn bị dùng `SupportService.updatePreparationStatus()` → `BookingDao.updatePreparationStatusBySupport()` → thông báo tới Employee.
4. **Thông báo**: Mọi hành động quan trọng gọi `NotificationService.pushToUser()`. Nếu bảng `notifications` thiếu, DAO ném `AppException`, Service log cảnh báo nhưng nghiệp vụ chính vẫn thành công.
5. **Xem thông báo**: Menu gọi `NotificationService.getMyNotifications()` → `NotificationDao.findByUserId()` và `markAllAsRead()`.
6. **Logging**: `NotificationLogger` ghi output console `[THÔNG BÁO] ...` và file `logs/app.log` (giúp kiểm tra lịch sử).

Luồng phụ như báo cáo, quản trị hỗ trợ cũng đi theo pattern: Presentation menu → Service xử lý nghiệp vụ/validation → DAO đọc/ghi DB → Model chứa dữ liệu trao đổi → Util hỗ trợ kết nối, log, validate.

