package com.company.booking.service;

import com.company.booking.dao.BookingDao;
import com.company.booking.dao.RoomDao;
import com.company.booking.model.Booking;
import com.company.booking.model.BookingStatus;
import com.company.booking.model.PreparationStatus;
import com.company.booking.model.Room;
import com.company.booking.util.AppException;
import com.company.booking.util.NotificationLogger;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class BookingService {
    // Xử lý nghiệp vụ đặt phòng cho Employee.
    private final BookingDao bookingDao = new BookingDao();
    private final RoomDao roomDao = new RoomDao();
    private final NotificationService notificationService = new NotificationService();

    // Validate sớm khung giờ đặt phòng để UI có thể báo lỗi ngay tại bước nhập thời gian.
    public void validateRoomTimeSlotOrThrow(int roomId, LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new AppException("Không được đặt lịch trong quá khứ");
        }
        if (!endTime.isAfter(startTime)) {
            throw new AppException("Thời gian kết thúc phải lớn hơn thời gian bắt đầu");
        }
        if (bookingDao.hasRoomConflict(roomId, startTime, endTime)) {
            throw new AppException("Phòng đã có lịch trùng trong khung giờ này");
        }
    }

    // Tạo booking mới sau khi qua các bước kiểm tra dữ liệu và kiểm tra xung đột.
    public int createBooking(int employeeId, int roomId, LocalDateTime startTime, LocalDateTime endTime,
                             int attendeeCount, Map<Integer, Integer> equipmentRequests,
                             Map<Integer, Integer> serviceRequests, String note) {
        validateRoomTimeSlotOrThrow(roomId, startTime, endTime);
        if (attendeeCount <= 0) {
            throw new AppException("Số người tham gia phải lớn hơn 0");
        }

        Room room = roomDao.findById(roomId).orElseThrow(() -> new AppException("Không tìm thấy phòng"));
        if (!room.isActive()) {
            throw new AppException("Phòng đã bị vô hiệu hóa");
        }
        if (attendeeCount > room.getCapacity()) {
            throw new AppException("Số người tham gia vượt quá sức chứa phòng");
        }

        Booking booking = new Booking();
        booking.setEmployeeId(employeeId);
        booking.setRoomId(roomId);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setAttendeeCount(attendeeCount);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPreparationStatus(PreparationStatus.NOT_STARTED);
        booking.setNote(note == null ? "" : note.trim());

        int bookingId = bookingDao.createBooking(
                booking,
                equipmentRequests == null ? Collections.emptyMap() : equipmentRequests,
                serviceRequests == null ? Collections.emptyMap() : serviceRequests
        );

        NotificationLogger.log("Nhân viên " + employeeId + " tạo booking mới: " + bookingId + " (PENDING)");
        notificationService.pushToUser(employeeId, "Booking #" + bookingId + " đã được tạo và đang chờ duyệt.");
        return bookingId;
    }

    // Lấy lịch họp của nhân viên đang đăng nhập.
    public List<Booking> getMyBookings(int employeeId) {
        return bookingDao.findByEmployeeId(employeeId);
    }

    // Hủy booking khi booking thuộc Employee và vẫn ở trạng thái PENDING.
    public void cancelPendingBooking(int bookingId, int employeeId) {
        bookingDao.cancelPendingByEmployee(bookingId, employeeId);
        NotificationLogger.log("Nhân viên " + employeeId + " đã hủy booking PENDING " + bookingId);
        notificationService.pushToUser(employeeId, "Bạn đã hủy booking #" + bookingId + " thành công.");
    }
}
