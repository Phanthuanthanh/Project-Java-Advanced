package com.company.booking.dao;

import com.company.booking.model.Room;
import com.company.booking.util.AppException;
import com.company.booking.util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoomDao {
    // DAO thao tác bảng rooms.

    // Tạo phòng mới và trả về ID.
    public int create(Room room) {
        String sql = "INSERT INTO rooms(name, capacity, location, fixed_equipment, is_active) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, room.getName());
            statement.setInt(2, room.getCapacity());
            statement.setString(3, room.getLocation());
            statement.setString(4, room.getFixedEquipment());
            statement.setBoolean(5, room.isActive());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new AppException("Tạo phòng thất bại: không lấy được ID");
        } catch (SQLException ex) {
            throw new AppException("Tạo phòng thất bại", ex);
        }
    }

    // Cập nhật phòng theo ID.
    public void update(Room room) {
        String sql = "UPDATE rooms SET name = ?, capacity = ?, location = ?, fixed_equipment = ?, is_active = ? WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, room.getName());
            statement.setInt(2, room.getCapacity());
            statement.setString(3, room.getLocation());
            statement.setString(4, room.getFixedEquipment());
            statement.setBoolean(5, room.isActive());
            statement.setInt(6, room.getId());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new AppException("Không tìm thấy phòng để cập nhật");
            }
        } catch (SQLException ex) {
            throw new AppException("Cập nhật phòng thất bại", ex);
        }
    }

    // Xóa phòng theo ID.
    public void delete(int roomId) {
        String sql = "DELETE FROM rooms WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new AppException("Không tìm thấy phòng để xóa");
            }
        } catch (SQLException ex) {
            throw new AppException("Xóa phòng thất bại", ex);
        }
    }

    // Tìm phòng theo ID.
    public Optional<Room> findById(int roomId) {
        String sql = "SELECT * FROM rooms WHERE id = ?";
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm phòng", ex);
        }
    }

    // Tìm phòng theo tên (không phân biệt hoa thường).
    public Optional<Room> findByName(String name) {
        String sql = "SELECT * FROM rooms WHERE LOWER(name) = LOWER(?)";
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
            throw new AppException("Không thể tìm phòng theo tên", ex);
        }
    }

    // Tìm kiếm phòng theo tên tương đối để hiển thị trên menu admin.
    public List<Room> searchByName(String keyword) {
        String sql = "SELECT * FROM rooms WHERE name LIKE ? ORDER BY id";
        List<Room> rooms = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + keyword + "%");
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }
            }
            return rooms;
        } catch (SQLException ex) {
            throw new AppException("Không thể tìm kiếm phòng", ex);
        }
    }

    // Lấy tất cả phòng để hiển thị/chọn phòng.
    public List<Room> findAll() {
        String sql = "SELECT * FROM rooms ORDER BY id";
        List<Room> rooms = new ArrayList<>();
        try (Connection connection = JDBCConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
            return rooms;
        } catch (SQLException ex) {
            throw new AppException("Không thể lấy danh sách phòng", ex);
        }
    }

    // Map một dòng ResultSet thành đối tượng Room.
    private Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getInt("id"));
        room.setName(rs.getString("name"));
        room.setCapacity(rs.getInt("capacity"));
        room.setLocation(rs.getString("location"));
        room.setFixedEquipment(rs.getString("fixed_equipment"));
        room.setActive(rs.getBoolean("is_active"));
        return room;
    }
}
