package com.company.booking.service;

import com.company.booking.dao.BookingDao;
import com.company.booking.model.Booking;
import com.company.booking.model.BookingStatus;
import com.company.booking.model.PreparationStatus;
import com.company.booking.util.AppException;
import com.company.booking.util.NotificationLogger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SupportService {
    // Xử lý nghiệp vụ của support staff với booking đã được phân công.
    private final BookingDao bookingDao = new BookingDao();
    private final NotificationService notificationService = new NotificationService();

    // Lấy danh sách booking đã được gán cho support staff.
    public List<Booking> getAssignedBookings(int supportStaffId) {
        return bookingDao.findBySupportStaffId(supportStaffId);
    }

    // Lọc lịch được phân công theo ngày bắt đầu cuộc họp.
    public List<Booking> getAssignedBookingsByDate(int supportStaffId, LocalDate date) {
        List<Booking> all = bookingDao.findBySupportStaffId(supportStaffId);
        List<Booking> filtered = new ArrayList<>();
        for (Booking booking : all) {
            if (booking.getStartTime().toLocalDate().equals(date)) {
                filtered.add(booking);
            }
        }
        return filtered;
    }

    // Lọc lịch chưa hoàn tất chuẩn bị (khác READY).
    public List<Booking> getAssignedUnfinishedBookings(int supportStaffId) {
        List<Booking> all = bookingDao.findBySupportStaffId(supportStaffId);
        List<Booking> filtered = new ArrayList<>();
        for (Booking booking : all) {
            if (booking.getPreparationStatus() != PreparationStatus.READY) {
                filtered.add(booking);
            }
        }
        return filtered;
    }

    // Cập nhật trạng thái chuẩn bị cho booking APPROVED.
    public void updatePreparationStatus(int bookingId, int supportStaffId, PreparationStatus status, String note) {
        Booking booking = bookingDao.findById(bookingId)
                .orElseThrow(() -> new AppException("Không tìm thấy booking"));
        if (booking.getStatus() != BookingStatus.APPROVED) {
            throw new AppException("Chỉ cập nhật được booking đã được duyệt");
        }

        // Chỉ support staff được phân công mới có quyền cập nhật trạng thái chuẩn bị.
        bookingDao.updatePreparationStatusBySupport(bookingId, supportStaffId, status, note);
        NotificationLogger.log("Support " + supportStaffId + " cập nhật booking " + bookingId + " -> " + status);
        notificationService.pushToUser(
                booking.getEmployeeId(),
                "Booking #" + bookingId + " đã cập nhật trạng thái chuẩn bị: " + status + "."
        );
    }
}
