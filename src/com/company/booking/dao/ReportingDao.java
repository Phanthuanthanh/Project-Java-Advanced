package com.company.booking.dao;

import com.company.booking.model.*;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportingDao {
	// DAO tổng hợp báo cáo chi phí và thống kê sử dụng phòng.

	public List<DepartmentCostReportRow> getDepartmentCostReport(int year, int month) {
		String sql = "SELECT COALESCE(NULLIF(TRIM(u.department), ''), 'Chưa phân phòng ban') AS department, "
				+ "COUNT(DISTINCT b.id) AS meeting_count, "
				+ "COALESCE(SUM(bd.quantity * s.unit_price), 0) AS total_cost "
				+ "FROM bookings b "
				+ "JOIN users u ON u.id = b.employee_id "
				+ "LEFT JOIN booking_details bd ON bd.booking_id = b.id AND bd.service_id IS NOT NULL "
				+ "LEFT JOIN services s ON s.id = bd.service_id "
				+ "WHERE b.status = 'APPROVED' AND YEAR(b.start_time) = ? AND MONTH(b.start_time) = ? "
				+ "GROUP BY COALESCE(NULLIF(TRIM(u.department), ''), 'Chưa phân phòng ban') "
				+ "ORDER BY total_cost DESC";

		List<DepartmentCostReportRow> list = new ArrayList<>();
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, year);
			statement.setInt(2, month);
			try (ResultSet rs = statement.executeQuery()) {
				while (rs.next()) {
					DepartmentCostReportRow row = new DepartmentCostReportRow();
					row.setDepartment(rs.getString("department"));
					row.setMeetingCount(rs.getInt("meeting_count"));
					row.setTotalCost(rs.getBigDecimal("total_cost"));
					list.add(row);
				}
			}
			return list;
		} catch (SQLException ex) {
			throw new AppException("Không thể lấy báo cáo chi phí theo phòng ban", ex);
		}
	}

	public List<BookingCostDetailRow> getBookingCostDetails(int year, int month) {
		String sql = "SELECT b.id AS booking_id, r.name AS room_name, u.username AS employee_username, "
				+ "b.start_time, b.end_time, "
				+ "COALESCE(GROUP_CONCAT(CONCAT(s.name, ' x', bd.quantity) ORDER BY s.name SEPARATOR ', '), 'Không có') AS services_text, "
				+ "COALESCE(SUM(bd.quantity * s.unit_price), 0) AS total_cost "
				+ "FROM bookings b "
				+ "JOIN rooms r ON r.id = b.room_id "
				+ "JOIN users u ON u.id = b.employee_id "
				+ "LEFT JOIN booking_details bd ON bd.booking_id = b.id AND bd.service_id IS NOT NULL "
				+ "LEFT JOIN services s ON s.id = bd.service_id "
				+ "WHERE b.status = 'APPROVED' AND YEAR(b.start_time) = ? AND MONTH(b.start_time) = ? "
				+ "GROUP BY b.id, r.name, u.username, b.start_time, b.end_time "
				+ "ORDER BY b.start_time";

		List<BookingCostDetailRow> list = new ArrayList<>();
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, year);
			statement.setInt(2, month);
			try (ResultSet rs = statement.executeQuery()) {
				while (rs.next()) {
					BookingCostDetailRow row = new BookingCostDetailRow();
					row.setBookingId(rs.getInt("booking_id"));
					row.setRoomName(rs.getString("room_name"));
					row.setEmployeeUsername(rs.getString("employee_username"));
					row.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
					row.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
					row.setServicesText(rs.getString("services_text"));
					row.setTotalCost(rs.getBigDecimal("total_cost"));
					list.add(row);
				}
			}
			return list;
		} catch (SQLException ex) {
			throw new AppException("Không thể lấy chi tiết chi phí booking", ex);
		}
	}

	public List<RoomUsageHourRow> getUsageByHour(int year, int month) {
		String sql = "SELECT HOUR(start_time) AS hour_slot, COUNT(*) AS usage_count "
				+ "FROM bookings WHERE status = 'APPROVED' AND YEAR(start_time) = ? AND MONTH(start_time) = ? "
				+ "GROUP BY HOUR(start_time) ORDER BY hour_slot";

		List<RoomUsageHourRow> list = new ArrayList<>();
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, year);
			statement.setInt(2, month);
			try (ResultSet rs = statement.executeQuery()) {
				while (rs.next()) {
					RoomUsageHourRow row = new RoomUsageHourRow();
					row.setHour(rs.getInt("hour_slot"));
					row.setUsageCount(rs.getInt("usage_count"));
					list.add(row);
				}
			}
			return list;
		} catch (SQLException ex) {
			throw new AppException("Không thể lấy thống kê theo giờ", ex);
		}
	}

	public List<RoomUsageDayRow> getUsageByDay(int year, int month) {
		String sql = "SELECT DAY(start_time) AS day_of_month, COUNT(*) AS usage_count "
				+ "FROM bookings WHERE status = 'APPROVED' AND YEAR(start_time) = ? AND MONTH(start_time) = ? "
				+ "GROUP BY DAY(start_time) ORDER BY day_of_month";

		List<RoomUsageDayRow> list = new ArrayList<>();
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, year);
			statement.setInt(2, month);
			try (ResultSet rs = statement.executeQuery()) {
				while (rs.next()) {
					RoomUsageDayRow row = new RoomUsageDayRow();
					row.setDayOfMonth(rs.getInt("day_of_month"));
					row.setUsageCount(rs.getInt("usage_count"));
					list.add(row);
				}
			}
			return list;
		} catch (SQLException ex) {
			throw new AppException("Không thể lấy thống kê theo ngày", ex);
		}
	}

	public List<RoomUsageRoomRow> getUsageByRoom(int year, int month) {
		String sql = "SELECT r.id AS room_id, r.name AS room_name, COUNT(b.id) AS usage_count "
				+ "FROM rooms r "
				+ "LEFT JOIN bookings b ON b.room_id = r.id "
				+ "AND b.status = 'APPROVED' AND YEAR(b.start_time) = ? AND MONTH(b.start_time) = ? "
				+ "GROUP BY r.id, r.name "
				+ "ORDER BY usage_count DESC, r.name";

		List<RoomUsageRoomRow> list = new ArrayList<>();
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, year);
			statement.setInt(2, month);
			try (ResultSet rs = statement.executeQuery()) {
				while (rs.next()) {
					RoomUsageRoomRow row = new RoomUsageRoomRow();
					row.setRoomId(rs.getInt("room_id"));
					row.setRoomName(rs.getString("room_name"));
					row.setUsageCount(rs.getInt("usage_count"));
					list.add(row);
				}
			}
			return list;
		} catch (SQLException ex) {
			throw new AppException("Không thể lấy thống kê theo phòng", ex);
		}
	}
}

