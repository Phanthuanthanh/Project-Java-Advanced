package com.company.booking.service;

import com.company.booking.dao.UserDao;
import com.company.booking.model.User;
import com.company.booking.util.AppException;
import com.company.booking.util.InputValidator;

public class ProfileService {
    // Xử lý nghiệp vụ hồ sơ cá nhân của người dùng.
    private final UserDao userDao = new UserDao();

    // Lấy thông tin user theo ID.
    public User getById(int userId) {
        return userDao.findById(userId).orElseThrow(() -> new AppException("Không tìm thấy user"));
    }

    // Cập nhật thông tin liên hệ của user sau khi kiểm tra.
    public void updateProfile(User user) {
        if (InputValidator.isBlank(user.getFullName())) {
            throw new AppException("Họ tên không được để trống");
        }
        if (InputValidator.isBlank(user.getDepartment())) {
            throw new AppException("Phòng ban không được để trống");
        }
        if (!InputValidator.isValidEmail(user.getEmail())) {
            throw new AppException("Email không hợp lệ");
        }
        if (!InputValidator.isValidPhone(user.getInternalPhone())) {
            throw new AppException("Số điện thoại nội bộ không hợp lệ");
        }
        userDao.updateProfile(user);
    }
}
