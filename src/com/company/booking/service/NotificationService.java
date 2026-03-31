package com.company.booking.service;

import com.company.booking.dao.NotificationDao;
import com.company.booking.model.Notification;
import com.company.booking.util.AppException;
import com.company.booking.util.InputValidator;
import com.company.booking.util.NotificationLogger;

import java.util.Collections;
import java.util.List;

public class NotificationService {
	// Dịch vụ thông báo theo từng user.
	private final NotificationDao notificationDao = new NotificationDao();

	public void pushToUser(int userId, String message) {
		if (userId <= 0) {
			throw new AppException("Người nhận thông báo không hợp lệ");
		}
		if (InputValidator.isBlank(message)) {
			throw new AppException("Nội dung thông báo không được để trống");
		}
		String clean = message.trim();
		try {
			notificationDao.create(userId, clean);
			NotificationLogger.log("Gửi thông báo đến user " + userId + ": " + clean);
		} catch (AppException ex) {
			// Không làm hỏng nghiệp vụ chính (đặt phòng/duyệt) nếu lưu thông báo lỗi.
			System.out.println("[CẢNH BÁO] Không thể lưu thông báo. Nghiệp vụ chính vẫn thành công.");
			NotificationLogger.log("Lỗi lưu thông báo cho user " + userId + ": " + ex.getMessage());
		}
	}

	public List<Notification> getMyNotifications(int userId) {
		try {
			return notificationDao.findByUserId(userId);
		} catch (AppException ex) {
			System.out.println("[CẢNH BÁO] Không thể tải danh sách thông báo.");
			NotificationLogger.log("Lỗi tải thông báo user " + userId + ": " + ex.getMessage());
			return Collections.emptyList();
		}
	}

	public void markAllAsRead(int userId) {
		try {
			notificationDao.markAllAsRead(userId);
		} catch (AppException ex) {
			System.out.println("[CẢNH BÁO] Không thể cập nhật trạng thái đã đọc.");
			NotificationLogger.log("Lỗi cập nhật đã đọc user " + userId + ": " + ex.getMessage());
		}
	}
}

