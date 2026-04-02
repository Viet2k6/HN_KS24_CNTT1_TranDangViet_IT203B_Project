package dao.impl;

import dao.RoomDAO;
import model.Room;
import util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAOImpl implements RoomDAO {

    @Override
    public boolean insert(Room room) {
        String sql = "insert into rooms(room_name, capacity, location, status) values (?, ?, ?, ?)";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getRoomName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getStatus());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi thêm phòng: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Room findById(int id) {
        String sql = "select * from rooms where room_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRoom(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm phòng theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Room findByName(String roomName) {
        String sql = "select * from rooms where room_name = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRoom(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm phòng theo tên: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        String sql = "select * from rooms";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRoom(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy danh sách phòng: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Room room) {
        String sql = "update rooms set room_name = ?, capacity = ?, location = ?, status = ? where room_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getRoomName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getStatus());
            ps.setInt(5, room.getRoomId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi cập nhật phòng: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Room> findAvailableRooms(Date date, Time startTime, Time endTime) {
        List<Room> list = new ArrayList<>();
        String sql = "select * from rooms where status = 'AVAILABLE' and room_id not in (" +
                "select room_id from bookings where booking_date = ? and status != 'CANCELLED' " +
                "and start_time < ? and end_time > ?)";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, date);
            ps.setTime(2, endTime);
            ps.setTime(3, startTime);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRoom(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm phòng trống: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean delete(int id) {
        String sql = "delete from rooms where room_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi xóa phòng: " + e.getMessage());
        }
        return false;
    }

    private Room mapRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomId(rs.getInt("room_id"));
        room.setRoomName(rs.getString("room_name"));
        room.setCapacity(rs.getInt("capacity"));
        room.setLocation(rs.getString("location"));
        room.setStatus(rs.getString("status"));
        return room;
    }
}
