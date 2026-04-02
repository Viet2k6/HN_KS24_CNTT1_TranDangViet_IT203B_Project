package dao.impl;

import dao.EquipmentDAO;
import model.Equipment;
import util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAOImpl implements EquipmentDAO {

    @Override
    public boolean insert(Equipment equipment) {
        String sql = "insert into equipments(equipment_name, total_quantity, available_quantity, status) values (?, ?, ?, ?)";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, equipment.getEquipmentName());
            ps.setInt(2, equipment.getTotalQuantity());
            ps.setInt(3, equipment.getAvailableQuantity());
            ps.setString(4, equipment.getStatus());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi thêm thiết bị: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Equipment findById(int id) {
        String sql = "select * from equipments where equipment_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEquipment(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm thiết bị theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Equipment> findAll() {
        List<Equipment> list = new ArrayList<>();
        String sql = "select * from equipments";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapEquipment(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy danh sách thiết bị: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Equipment equipment) {
        String sql = "update equipments set equipment_name = ?, total_quantity = ?, available_quantity = ?, status = ? where equipment_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, equipment.getEquipmentName());
            ps.setInt(2, equipment.getTotalQuantity());
            ps.setInt(3, equipment.getAvailableQuantity());
            ps.setString(4, equipment.getStatus());
            ps.setInt(5, equipment.getEquipmentId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi cập nhật thiết bị: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateAvailableQuantity(int equipmentId, int availableQuantity) {
        String sql = "update equipments set available_quantity = ? where equipment_id = ?";
        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, availableQuantity);
            ps.setInt(2, equipmentId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi cập nhật số lượng thiết bị: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "delete from equipments where equipment_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi xóa thiết bị: " + e.getMessage());
        }
        return false;
    }

    private Equipment mapEquipment(ResultSet rs) throws SQLException {
        Equipment equipment = new Equipment();
        equipment.setEquipmentId(rs.getInt("equipment_id"));
        equipment.setEquipmentName(rs.getString("equipment_name"));
        equipment.setTotalQuantity(rs.getInt("total_quantity"));
        equipment.setAvailableQuantity(rs.getInt("available_quantity"));
        equipment.setStatus(rs.getString("status"));
        return equipment;
    }
}
