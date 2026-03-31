package com.company.booking.dao;

import com.company.booking.model.Booking;
import com.company.booking.model.BookingStatus;
import com.company.booking.model.PreparationStatus;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookingDao {
    // DAO thao tác bảng bookings và bảng chi tiết booking_details.

    // Tạo booking và lưu kèm thiết bị/dịch vụ trong một transaction.
    public int createBooking(Booking booking, Map<Integer, Integer> equipmentRequests, Map<Integer, Integer> serviceRequests) {
        String bookingSql = "INSERT INTO bookings(room_id, employee_id, support_staff_id, start_time, end_time, attendee_count, status, preparation_status, note) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String equipmentSql = "INSERT INTO booking_details(booking_id, equipment_id, service_id, quantity) VALUES (?, ?, NULL, ?)";
        String serviceSql = "INSERT INTO booking_details(booking_id, equipment_id, service_id, quantity) VALUES (?, NULL, ?, ?)";

        try (Connection connection = JDBCConnection.getConnection()) {

            connection.setAutoCommit(false);
            try (PreparedStatement bookingStmt = connection.prepareStatement(bookingSql, Statement.RETURN_GENERATED_KEYS)) {
                bookingStmt.setInt(1, booking.getRoomId());
                bookingStmt.setInt(2, booking.getEmployeeId());
                if (booking.getSupportStaffId() == null) {
                    bookingStmt.setNull(3, Types.INTEGER);
                } else {
                    bookingStmt.setInt(3, booking.getSupportStaffId());
                }
                bookingStmt.setTimestamp(4, Timestamp.valueOf(booking.getStartTime()));
                bookingStmt.setTimestamp(5, Timestamp.valueOf(booking.getEndTime()));
                bookingStmt.setInt(6, booking.getAttendeeCount());
                bookingStmt.setString(7, booking.getStatus().name());
                bookingStmt.setString(8, booking.getPreparationStatus().name());
                bookingStmt.setString(9, booking.getNote());
                bookingStmt.executeUpdate();

                int bookingId;
                try (ResultSet keys = bookingStmt.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new AppException("Không thể tạo booking: không lấy được ID");
                    }
                    bookingId = keys.getInt(1);
                }

                try (PreparedStatement equipmentStmt = connection.prepareStatement(equipmentSql)) {
                    // Mỗi dòng chi tiết thiết bị sẽ có equipment_id, còn service_id để NULL.
                    for (Map.Entry<Integer, Integer> entry : equipmentRequests.entrySet()) {
                        equipmentStmt.setInt(1, bookingId);
                        equipmentStmt.setInt(2, entry.getKey());
                        equipmentStmt.setInt(3, entry.getValue());
                        equipmentStmt.addBatch();
                    }
                    equipmentStmt.executeBatch();
                }

                try (PreparedStatement serviceStmt = connection.prepareStatement(serviceSql)) {
                    // Mỗi dòng chi tiết dịch vụ sẽ có service_id, còn equipment_id để NULL.
                    for (Map.Entry<Integer, Integer> entry : serviceRequests.entrySet()) {
                        serviceStmt.setInt(1, bookingId);
                        serviceStmt.setInt(2, entry.getKey());
                        serviceStmt.setInt(3, entry.getValue());
                        serviceStmt.addBatch();
                    }
                    serviceStmt.executeBatch();
                }

                connection.commit();
                return bookingId;
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new AppException("Tạo booking thất bại", ex);
        }
    }

    // Kiểm tra xung đột lịch trong cùng một phòng.
    public boolean hasRoomConflict(int roomId, LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE room_id = ? AND status IN ('PENDING','APPROVED') "
                + "AND NOT (? >= end_time OR ? <= start_time)";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Bị trùng khi khoảng thời gian yêu cầu không nằm hẳn trước hoặc sau booking hiện có.
            statement.setInt(1, roomId);
            statement.setTimestamp(2, Timestamp.valueOf(startTime));
            statement.setTimestamp(3, Timestamp.valueOf(endTime));
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new AppException("Không thể kiểm tra xung đột lịch", ex);
        }
    }

    // Kiểm tra xung đột phòng khi cần bỏ qua một booking cụ thể (dùng lúc admin duyệt).
    public boolean hasRoomConflictExcludingBooking(int roomId, LocalDateTime startTime,
                                                   LocalDateTime endTime, int excludedBookingId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE room_id = ? AND status = 'APPROVED' AND id <> ? "
                + "AND NOT (? >= end_time OR ? <= start_time)";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            statement.setInt(2, excludedBookingId);
            statement.setTimestamp(3, Timestamp.valueOf(startTime));
            statement.setTimestamp(4, Timestamp.valueOf(endTime));
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new AppException("Không thể kiểm tra xung đột lịch khi duyệt", ex);
        }
    }

    // Lấy booking trạng thái PENDING cho admin duyệt.
    public List<Booking> findPendingBookings() {
        return findByStatus(BookingStatus.PENDING);
    }

    // Lấy booking theo employee.
    public List<Booking> findByEmployeeId(int employeeId) {
        String sql = "SELECT * FROM bookings WHERE employee_id = ? ORDER BY start_time DESC";
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
            return bookings;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy lịch của nhân viên", ex);
        }
    }

    // Lấy booking đã được gán cho support và đã APPROVED.
    public List<Booking> findBySupportStaffId(int supportStaffId) {
        String sql = "SELECT * FROM bookings WHERE support_staff_id = ? AND status = 'APPROVED' ORDER BY start_time";
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supportStaffId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
            return bookings;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy danh sách công việc hỗ trợ", ex);
        }
    }

    // Tìm một booking theo ID.
    public Optional<Booking> findById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm booking", ex);
        }
    }

    // Cập nhật kết quả duyệt booking (APPROVED/REJECTED).
    public void updateApproval(int bookingId, BookingStatus status, Integer supportStaffId, String note) {
        String sql = "UPDATE bookings SET status = ?, support_staff_id = ?, note = ? WHERE id = ? AND status = 'PENDING'";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            if (supportStaffId == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, supportStaffId);
            }
            statement.setString(3, note);
            statement.setInt(4, bookingId);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new AppException("Chỉ cập nhật được booking đang ở trạng thái PENDING");
            }
        } catch (SQLException ex) {
            throw new AppException("Cập nhật duyệt booking thất bại", ex);
        }
    }

    // Cập nhật trạng thái chuẩn bị (dùng chung).
    public void updatePreparationStatus(int bookingId, PreparationStatus preparationStatus, String note) {
        String sql = "UPDATE bookings SET preparation_status = ?, note = ? WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, preparationStatus.name());
            statement.setString(2, note);
            statement.setInt(3, bookingId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Cập nhật trạng thái chuẩn bị thất bại", ex);
        }
    }

    // Cập nhật trạng thái chuẩn bị bởi đúng support staff được phân công.
    public void updatePreparationStatusBySupport(int bookingId, int supportStaffId,
                                                 PreparationStatus preparationStatus, String note) {
        String sql = "UPDATE bookings SET preparation_status = ?, note = ? "
                + "WHERE id = ? AND support_staff_id = ? AND status = 'APPROVED'";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, preparationStatus.name());
            statement.setString(2, note);
            statement.setInt(3, bookingId);
            statement.setInt(4, supportStaffId);

            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new AppException("Bạn không được phân công booking này hoặc booking chưa được duyệt");
            }
        } catch (SQLException ex) {
            throw new AppException("Cập nhật trạng thái chuẩn bị thất bại", ex);
        }
    }

    // Employee hủy booking của chính mình khi vẫn PENDING.
    public void cancelPendingByEmployee(int bookingId, int employeeId) {
        String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ? AND employee_id = ? AND status = 'PENDING'";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bookingId);
            statement.setInt(2, employeeId);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new AppException("Chỉ hủy được booking của bạn đang ở trạng thái PENDING");
            }
        } catch (SQLException ex) {
            throw new AppException("Hủy booking thất bại", ex);
        }
    }

    // Lấy booking theo trạng thái.
    private List<Booking> findByStatus(BookingStatus status) {
        String sql = "SELECT * FROM bookings WHERE status = ? ORDER BY start_time";
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }
            }
            return bookings;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy danh sách booking", ex);
        }
    }

    // Map một dòng ResultSet thành đối tượng Booking.
    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setId(rs.getInt("id"));
        booking.setRoomId(rs.getInt("room_id"));
        booking.setEmployeeId(rs.getInt("employee_id"));
        int supportId = rs.getInt("support_staff_id");
        booking.setSupportStaffId(rs.wasNull() ? null : supportId);
        booking.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        booking.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        booking.setAttendeeCount(rs.getInt("attendee_count"));
        booking.setStatus(BookingStatus.valueOf(rs.getString("status")));
        booking.setPreparationStatus(PreparationStatus.valueOf(rs.getString("preparation_status")));
        booking.setNote(rs.getString("note"));
        return booking;
    }
}

