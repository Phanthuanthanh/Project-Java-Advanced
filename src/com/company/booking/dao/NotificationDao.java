package com.company.booking.dao;

import com.company.booking.model.Notification;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDao {
	// DAO thao tác bảng notifications.

	public int create(int userId, String message) {
		String sql = "INSERT INTO notifications(user_id, message, is_read) VALUES (?, ?, 0)";
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			statement.setInt(1, userId);
			statement.setString(2, message);
			statement.executeUpdate();
			try (ResultSet keys = statement.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getInt(1);
				}
			}
			throw new AppException("Không thể tạo thông báo");
		} catch (SQLException ex) {
			throw new AppException("Tạo thông báo thất bại", ex);
		}
	}

	public List<Notification> findByUserId(int userId) {
		String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC, id DESC";
		List<Notification> list = new ArrayList<>();
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, userId);
			try (ResultSet rs = statement.executeQuery()) {
				while (rs.next()) {
					list.add(mapRow(rs));
				}
			}
			return list;
		} catch (SQLException ex) {
			throw new AppException("Không thể lấy danh sách thông báo", ex);
		}
	}

	public void markAllAsRead(int userId) {
		String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ? AND is_read = 0";
		try (Connection connection = JDBCConnection.getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setInt(1, userId);
			statement.executeUpdate();
		} catch (SQLException ex) {
			throw new AppException("Không thể cập nhật trạng thái thông báo", ex);
		}
	}

	private Notification mapRow(ResultSet rs) throws SQLException {
		Notification notification = new Notification();
		notification.setId(rs.getInt("id"));
		notification.setUserId(rs.getInt("user_id"));
		notification.setMessage(rs.getString("message"));
		notification.setRead(rs.getBoolean("is_read"));
		Timestamp created = rs.getTimestamp("created_at");
		if (created != null) {
			notification.setCreatedAt(created.toLocalDateTime());
		}
		return notification;
	}
}

