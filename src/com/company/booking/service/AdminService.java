package com.company.booking.service;

import com.company.booking.dao.BookingDao;
import com.company.booking.dao.EquipmentDao;
import com.company.booking.dao.RoomDao;
import com.company.booking.dao.ServiceItemDao;
import com.company.booking.dao.UserDao;
import com.company.booking.model.Booking;
import com.company.booking.model.BookingStatus;
import com.company.booking.model.Equipment;
import com.company.booking.model.Role;
import com.company.booking.model.Room;
import com.company.booking.model.ServiceItem;
import com.company.booking.model.User;
import com.company.booking.util.AppException;
import com.company.booking.util.InputValidator;
import com.company.booking.util.NotificationLogger;
import com.company.booking.util.PasswordHash;

import java.math.BigDecimal;
import java.util.List;

public class AdminService {
    // Tầng nghiệp vụ của Admin: quản lý tài nguyên, duyệt booking, quản lý tài khoản nội bộ.
    private final RoomDao roomDao = new RoomDao();
    private final EquipmentDao equipmentDao = new EquipmentDao();
    private final ServiceItemDao serviceItemDao = new ServiceItemDao();
    private final BookingDao bookingDao = new BookingDao();
    private final UserDao userDao = new UserDao();
    private final AuthService authService = new AuthService();
    private final NotificationService notificationService = new NotificationService();

    // Tạo phòng họp mới.
    public int createRoom(String name, int capacity, String location, String fixedEquipment) {
        if (InputValidator.isBlank(name) || InputValidator.isBlank(location)) {
            throw new AppException("Tên phòng và vị trí không được để trống");
        }
        if (capacity <= 0) {
            throw new AppException("Sức chứa phòng phải lớn hơn 0");
        }
        Room room = new Room();
        room.setName(name.trim());
        room.setCapacity(capacity);
        room.setLocation(location.trim());
        room.setFixedEquipment(fixedEquipment == null ? "" : fixedEquipment.trim());
        room.setActive(true);
        return roomDao.create(room);
    }

    // Cập nhật thông tin phòng.
    public void updateRoom(Room room) {
        if (room.getCapacity() <= 0) {
            throw new AppException("Sức chứa phòng phải lớn hơn 0");
        }
        roomDao.update(room);
    }

    // Xóa phòng theo ID.
    public void deleteRoom(int roomId) {
        roomDao.delete(roomId);
    }

    // Lấy danh sách toàn bộ phòng.
    public List<Room> getAllRooms() {
        return roomDao.findAll();
    }

    // Tạo thiết bị dùng chung mới.
    public int createEquipment(String name, int total, int available, String status) {
        if (InputValidator.isBlank(name) || InputValidator.isBlank(status)) {
            throw new AppException("Tên thiết bị và tình trạng không được để trống");
        }
        if (total <= 0 || available < 0 || available > total) {
            throw new AppException("Số lượng thiết bị không hợp lệ");
        }

        Equipment equipment = new Equipment();
        equipment.setName(name.trim());
        equipment.setTotalQuantity(total);
        equipment.setAvailableQuantity(available);
        equipment.setStatus(status.trim());
        return equipmentDao.create(equipment);
    }

    // Cập nhật thiết bị.
    public void updateEquipment(Equipment equipment) {
        if (equipment.getTotalQuantity() <= 0 || equipment.getAvailableQuantity() < 0) {
            throw new AppException("Số lượng thiết bị không hợp lệ");
        }
        equipmentDao.update(equipment);
    }

    // Xóa thiết bị theo ID.
    public void deleteEquipment(int equipmentId) {
        equipmentDao.delete(equipmentId);
    }

    // Lấy danh sách thiết bị.
    public List<Equipment> getAllEquipment() {
        return equipmentDao.findAll();
    }

    // Tạo dịch vụ đi kèm booking.
    public int createService(String name, BigDecimal price) {
        if (InputValidator.isBlank(name)) {
            throw new AppException("Tên dịch vụ không được để trống");
        }
        if (price == null || price.signum() < 0) {
            throw new AppException("Đơn giá dịch vụ không hợp lệ");
        }
        ServiceItem item = new ServiceItem();
        item.setName(name.trim());
        item.setUnitPrice(price);
        item.setActive(true);
        return serviceItemDao.create(item);
    }

    // Lấy danh sách dịch vụ.
    public List<ServiceItem> getAllServices() {
        return serviceItemDao.findAll();
    }



    // Lấy các booking đang chờ duyệt.
    public List<Booking> getPendingBookings() {
        return bookingDao.findPendingBookings();
    }

    // Duyệt booking và gán support phụ trách.
    public void approveBooking(int bookingId, int supportStaffId, String note, int adminUserId) {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new AppException("Không tìm thấy booking"));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new AppException("Chỉ duyệt được booking đang ở trạng thái PENDING");
        }

        // Chặn tình huống room vừa phát sinh trùng lịch APPROVED trong lúc chờ duyệt.
        if (bookingDao.hasRoomConflictExcludingBooking(
                booking.getRoomId(), booking.getStartTime(), booking.getEndTime(), booking.getId())) {
            throw new AppException("Không thể duyệt: phòng đã phát sinh lịch trùng ở khung giờ này");
        }

        User support = userDao.findById(supportStaffId)
                .orElseThrow(() -> new AppException("Không tìm thấy support staff"));
        if (support.getRole() != Role.SUPPORT) {
            throw new AppException("Người được gán không phải support staff");
        }

        bookingDao.updateApproval(bookingId, BookingStatus.APPROVED, supportStaffId, note);
        NotificationLogger.log("Booking " + bookingId + " đã được duyệt và gán cho support " + supportStaffId);
        notificationService.pushToUser(booking.getEmployeeId(), "Booking #" + bookingId + " đã được duyệt.");
        notificationService.pushToUser(supportStaffId, "Bạn được phân công chuẩn bị booking #" + bookingId + ".");
        notificationService.pushToUser(adminUserId, "Bạn đã duyệt booking #" + bookingId + " và phân công support #" + supportStaffId + ".");
    }

    // Từ chối booking PENDING.
    public void rejectBooking(int bookingId, String note, int adminUserId) {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new AppException("Không tìm thấy booking"));

        bookingDao.updateApproval(bookingId, BookingStatus.REJECTED, null, note);
        NotificationLogger.log("Booking " + bookingId + " đã bị từ chối");
        notificationService.pushToUser(booking.getEmployeeId(), "Booking #" + bookingId + " đã bị từ chối.");
        notificationService.pushToUser(adminUserId, "Bạn đã từ chối booking #" + bookingId + ".");
    }

    // Tạo tài khoản SUPPORT hoặc ADMIN.
    public User createSupportAccount(String username, String password, String fullName, String email,
                                     String department, String internalPhone, Role role) {
        if (role != Role.SUPPORT && role != Role.ADMIN) {
            throw new AppException("Chỉ tạo được tài khoản SUPPORT hoặc ADMIN");
        }
        authService.validateCommonInfo(username, password, fullName, email, department, internalPhone);
        if (userDao.findByUsername(username).isPresent()) {
            throw new AppException("Username đã tồn tại");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(PasswordHash.hashPassword(password));
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setDepartment(department.trim());
        user.setInternalPhone(internalPhone.trim());
        user.setRole(role);
        user.setActive(true);
        int id = userDao.create(user);
        user.setId(id);
        NotificationLogger.log("Đã tạo tài khoản " + role + " mới: " + username);
        return user;
    }

    // Lấy danh sách tài khoản SUPPORT đang hoạt động.
    public List<User> getSupportStaffList() {
        return userDao.findByRole(Role.SUPPORT);
    }

    // Kiểm tra nhanh username có đang trùng hay không cho UI.
    public boolean isUsernameAvailable(String username) {
        return authService.isUsernameAvailable(username);
    }

    // Kiểm tra nhanh độ dài mật khẩu tối thiểu cho UI.
    public boolean isValidPasswordLength(String password) {
        return authService.isValidPasswordLength(password);
    }
}
