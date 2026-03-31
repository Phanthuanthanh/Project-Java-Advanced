package com.company.booking.dao;

import com.company.booking.model.ServiceItem;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ServiceItemDao {
    // DAO thao tác bảng services (dịch vụ đi kèm).

    // Tạo dịch vụ mới và trả về ID.
    public int create(ServiceItem item) {
        String sql = "INSERT INTO services(name, unit_price, is_active) VALUES (?, ?, ?)";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, item.getName());
            statement.setBigDecimal(2, item.getUnitPrice());
            statement.setBoolean(3, item.isActive());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new AppException("Tạo dịch vụ thất bại: không lấy được ID");
        } catch (SQLException ex) {
            throw new AppException("Tạo dịch vụ thất bại", ex);
        }
    }

    // Cập nhật dịch vụ theo ID.
    public void update(ServiceItem item) {
        String sql = "UPDATE services SET name = ?, unit_price = ?, is_active = ? WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, item.getName());
            statement.setBigDecimal(2, item.getUnitPrice());
            statement.setBoolean(3, item.isActive());
            statement.setInt(4, item.getId());

            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new AppException("Không tìm thấy dịch vụ để cập nhật");
            }
        } catch (SQLException ex) {
            throw new AppException("Cập nhật dịch vụ thất bại", ex);
        }
    }

    // Xóa dịch vụ theo ID.
    public void delete(int serviceId) {
        String sql = "DELETE FROM services WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, serviceId);

            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new AppException("Không tìm thấy dịch vụ để xóa");
            }
        } catch (SQLException ex) {
            throw new AppException("Xóa dịch vụ thất bại", ex);
        }
    }

    // Tìm dịch vụ theo ID.
    public Optional<ServiceItem> findById(int id) {
        String sql = "SELECT * FROM services WHERE id = ?";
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
            throw new AppException("Không thể tìm dịch vụ theo id", ex);
        }
    }

    // Tìm dịch vụ theo tên để kiểm tra trùng.
    public Optional<ServiceItem> findByName(String name) {
        String sql = "SELECT * FROM services WHERE LOWER(name) = LOWER(?)";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm dịch vụ theo tên", ex);
        }
    }

    // Lấy danh sách toàn bộ dịch vụ.
    public List<ServiceItem> findAll() {
        String sql = "SELECT * FROM services ORDER BY id";
        List<ServiceItem> services = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                services.add(mapRow(rs));
            }
            return services;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy danh sách dịch vụ", ex);
        }
    }

    // Map một dòng kết quả sang đối tượng ServiceItem.
    private ServiceItem mapRow(ResultSet rs) throws SQLException {
        ServiceItem item = new ServiceItem();
        item.setId(rs.getInt("id"));
        item.setName(rs.getString("name"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        item.setActive(rs.getBoolean("is_active"));
        return item;
    }
}
