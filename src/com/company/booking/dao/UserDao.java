package com.company.booking.dao;

import com.company.booking.model.Role;
import com.company.booking.model.User;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {
    // DAO thao tác bảng users.

    // Tìm user theo username để đăng nhập/kiểm tra trùng username.
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm user theo username", ex);
        }
    }

    // Tìm user theo ID.
    public Optional<User> findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm user theo id", ex);
        }
    }

    // Tạo mới user và trả về ID vừa tạo.
    public int create(User user) {
        String sql = "INSERT INTO users(username, password_hash, full_name, email, department, internal_phone, role, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getFullName());
            statement.setString(4, user.getEmail());
            statement.setString(5, user.getDepartment());
            statement.setString(6, user.getInternalPhone());
            statement.setString(7, user.getRole().name());
            statement.setBoolean(8, user.isActive());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new AppException("Tạo user thất bại: không lấy được ID");
        } catch (SQLException ex) {
            throw new AppException("Tạo user thất bại", ex);
        }
    }

    // Cập nhật thông tin hồ sơ cơ bản của user.
    public void updateProfile(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ?, department = ?, internal_phone = ? WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getDepartment());
            statement.setString(4, user.getInternalPhone());
            statement.setInt(5, user.getId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new AppException("Cập nhật hồ sơ thất bại", ex);
        }
    }

    // Lấy danh sách user theo role, chỉ lấy tài khoản đang hoạt động.
    public List<User> findByRole(Role role) {
        String sql = "SELECT * FROM users WHERE role = ? AND is_active = 1 ORDER BY id";
        List<User> users = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
            return users;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy danh sách user theo role", ex);
        }
    }

    // Lấy toàn bộ user để admin quản lý tài khoản.
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<User> users = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy danh sách user", ex);
        }
    }

    // Map một dòng ResultSet thành đối tượng User.
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setDepartment(rs.getString("department"));
        user.setInternalPhone(rs.getString("internal_phone"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setActive(rs.getBoolean("is_active"));
        return user;
    }
}

