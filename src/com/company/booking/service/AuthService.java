package com.company.booking.service;

import com.company.booking.dao.UserDao;
import com.company.booking.model.Role;
import com.company.booking.model.User;
import com.company.booking.util.AppException;
import com.company.booking.util.InputValidator;
import com.company.booking.util.PasswordHash;

public class AuthService {
    // Xử lý đăng ký, đăng nhập và kiểm tra thông tin tài khoản.
    private final UserDao userDao = new UserDao();

    // Đăng ký tài khoản Employee mới.
    public User registerEmployee(String username, String plainPassword, String fullName,
                                 String email, String department, String internalPhone) {
        validateCommonInfo(username, plainPassword, fullName, email, department, internalPhone);
        if (userDao.findByUsername(username).isPresent()) {
            throw new AppException("Username đã tồn tại");
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(PasswordHash.hashPassword(plainPassword));
        user.setFullName(fullName.trim());
        user.setEmail(email.trim());
        user.setDepartment(department.trim());
        user.setInternalPhone(internalPhone.trim());
        user.setRole(Role.EMPLOYEE);
        user.setActive(true);
        int userId = userDao.create(user);
        user.setId(userId);
        return user;
    }

    // Đăng nhập bằng username/password.
    public User login(String username, String plainPassword) {
        User user = userDao.findByUsername(username)
                .orElseThrow(() -> new AppException("Sai username hoặc mật khẩu"));
        if (!user.isActive()) {
            throw new AppException("Tài khoản đã bị vô hiệu hóa");
        }
        if (!PasswordHash.verifyPassword(plainPassword, user.getPasswordHash())) {
            throw new AppException("Sai username hoặc mật khẩu");
        }
        return user;
    }

    // Kiểm tra nhanh username có thể dùng hay không (dùng cho validate tức thời ở UI).
    public boolean isUsernameAvailable(String username) {
        if (InputValidator.isBlank(username)) {
            return false;
        }
        return userDao.findByUsername(username.trim()).isEmpty();
    }

    // Kiểm tra nhanh độ dài mật khẩu tối thiểu.
    public boolean isValidPasswordLength(String plainPassword) {
        return plainPassword != null && plainPassword.length() >= 6;
    }

    // Kiểm tra dữ liệu dùng chung khi tạo tài khoản.
    void validateCommonInfo(String username, String plainPassword, String fullName,
                            String email, String department, String internalPhone) {
        if (InputValidator.isBlank(username) || InputValidator.isBlank(plainPassword) || InputValidator.isBlank(fullName)) {
            throw new AppException("Username, mật khẩu và họ tên không được để trống");
        }
        if (InputValidator.isBlank(department)) {
            throw new AppException("Phòng ban không được để trống");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new AppException("Email không hợp lệ");
        }
        if (!InputValidator.isValidPhone(internalPhone)) {
            throw new AppException("Số điện thoại nội bộ không hợp lệ");
        }
        if (plainPassword.length() < 6) {
            throw new AppException("Mật khẩu phải có ít nhất 6 ký tự");
        }
    }
}
