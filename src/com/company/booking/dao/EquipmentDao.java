package com.company.booking.dao;

import com.company.booking.model.Equipment;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipmentDao {

    // DAO này chỉ tập trung thao tác CSDL cho bảng equipments.

    // Tạo thiết bị mới và trả về ID vừa tạo.
    public int create(Equipment equipment) {
        String sql = "INSERT INTO equipments(name, total_quantity, available_quantity, status) VALUES (?, ?, ?, ?)";
        // Dùng try-with-resources để tự động đóng Connection/PreparedStatement sau khi dùng xong.
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Gắn dữ liệu vào dấu ? theo đúng thứ tự trong câu SQL.
            statement.setString(1, equipment.getName());
            statement.setInt(2, equipment.getTotalQuantity());
            statement.setInt(3, equipment.getAvailableQuantity());
            statement.setString(4, equipment.getStatus());
            statement.executeUpdate();

            // Lấy ID từ DB để gán lại cho đối tượng ở lớp service/presentation nếu cần.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new AppException("Tạo thiết bị thất bại: không lấy được ID");
        } catch (SQLException ex) {
            throw new AppException("Tạo thiết bị thất bại", ex);
        }
    }

    // Cập nhật thông tin thiết bị theo ID.
    public void update(Equipment equipment) {
        String sql = "UPDATE equipments SET name = ?, total_quantity = ?, available_quantity = ?, status = ? WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Cập nhật theo ID để đảm bảo đúng bản ghi cần sửa.
            statement.setString(1, equipment.getName());
            statement.setInt(2, equipment.getTotalQuantity());
            statement.setInt(3, equipment.getAvailableQuantity());
            statement.setString(4, equipment.getStatus());
            statement.setInt(5, equipment.getId());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new AppException("Không tìm thấy thiết bị để cập nhật");
            }
        } catch (SQLException ex) {
            throw new AppException("Cập nhật thiết bị thất bại", ex);
        }
    }

    // Xóa thiết bị theo ID.
    public void delete(int equipmentId) {
        String sql = "DELETE FROM equipments WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Xóa vật lý dữ liệu. Nếu cần an toàn hơn, có thể đổi sang soft delete.
            statement.setInt(1, equipmentId);
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new AppException("Không tìm thấy thiết bị để xóa");
            }
        } catch (SQLException ex) {
            throw new AppException("Xóa thiết bị thất bại", ex);
        }
    }

    // Tìm 1 thiết bị theo ID; trả về Optional.empty() nếu không tồn tại.
    public Optional<Equipment> findById(int equipmentId) {
        String sql = "SELECT * FROM equipments WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, equipmentId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            // Không tìm thấy dữ liệu thì trả về rỗng thay vì ném lỗi.
            return Optional.empty();
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm thiết bị", ex);
        }
    }

    // Tìm thiết bị theo tên để kiểm tra trùng.
    public Optional<Equipment> findByName(String name) {
        String sql = "SELECT * FROM equipments WHERE LOWER(name) = LOWER(?)";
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
            throw new AppException("Không thể tìm thiết bị theo tên", ex);
        }
    }

    // Lấy toàn bộ thiết bị, sắp xếp theo ID tăng dần để hiển thị ổn định.
    public List<Equipment> findAll() {
        String sql = "SELECT * FROM equipments ORDER BY id";
        List<Equipment> equipments = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            // Duyệt từng dòng kết quả và map sang object Java.
            while (rs.next()) {
                equipments.add(mapRow(rs));
            }
            return equipments;
        } catch (SQLException ex) {
            // Quy đổi lỗi SQL sang lỗi nghiệp vụ để presentation hiển thị thân thiện hơn.
            throw new AppException("Không thể lấy danh sách thiết bị", ex);
        }
    }

    // Chuyển một dòng dữ liệu ResultSet thành đối tượng Equipment.
    private Equipment mapRow(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setId(rs.getInt("id"));
        equipment.setName(rs.getString("name"));
        equipment.setTotalQuantity(rs.getInt("total_quantity"));
        equipment.setAvailableQuantity(rs.getInt("available_quantity"));
        equipment.setStatus(rs.getString("status"));
        return equipment;
    }
}

