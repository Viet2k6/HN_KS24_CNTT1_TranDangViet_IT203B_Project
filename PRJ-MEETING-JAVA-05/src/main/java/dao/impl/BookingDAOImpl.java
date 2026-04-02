package dao.impl;

import dao.BookingDAO;
import model.Booking;
import util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAOImpl implements BookingDAO {

    @Override
    public boolean insert(Booking booking) {
        return insertAndGetId(booking) > 0;
    }

    @Override
    public int insertAndGetId(Booking booking) {
        String sql = "insert into bookings(user_id, room_id, booking_date, start_time, end_time, purpose, status, assigned_to, prep_status) values (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getRoomId());
            ps.setDate(3, booking.getBookingDate());
            ps.setTime(4, booking.getStartTime());
            ps.setTime(5, booking.getEndTime());
            ps.setString(6, booking.getPurpose());
            ps.setString(7, booking.getStatus());
            if (booking.getAssignedTo() != null) {
                ps.setInt(8, booking.getAssignedTo());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.setString(9, booking.getPrepStatus());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi thêm đặt phòng: " + e.getMessage());
        }
        return -1;
    }

    @Override
    public List<Booking> findConflictingBookings(int roomId, Date date, Time startTime, Time endTime) {
        List<Booking> list = new ArrayList<>();
        String sql = "select * from bookings where room_id = ? and booking_date = ? and status != 'CANCELLED' " +
                "and start_time < ? and end_time > ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setDate(2, date);
            ps.setTime(3, endTime);
            ps.setTime(4, startTime);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi kiểm tra xung đột đặt phòng: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Booking findById(int id) {
        String sql = "select * from bookings where booking_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBooking(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm đặt phòng theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Booking> findAll() {
        List<Booking> list = new ArrayList<>();
        String sql = "select * from bookings";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy danh sách đặt phòng: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Booking> findByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "select * from bookings where user_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy lịch sử đặt phòng: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Booking> findByAssignedTo(int supportId) {
        List<Booking> list = new ArrayList<>();
        String sql = "select * from bookings where assigned_to = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, supportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBooking(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy công việc của Support: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(Booking booking) {
        String sql = "update bookings set user_id = ?, room_id = ?, booking_date = ?, start_time = ?, end_time = ?, purpose = ?, status = ?, assigned_to = ?, prep_status = ? where booking_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getRoomId());
            ps.setDate(3, booking.getBookingDate());
            ps.setTime(4, booking.getStartTime());
            ps.setTime(5, booking.getEndTime());
            ps.setString(6, booking.getPurpose());
            ps.setString(7, booking.getStatus());
            if (booking.getAssignedTo() != null) {
                ps.setInt(8, booking.getAssignedTo());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.setString(9, booking.getPrepStatus());
            ps.setInt(10, booking.getBookingId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi cập nhật đặt phòng: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "delete from bookings where booking_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi xóa đặt phòng: " + e.getMessage());
        }
        return false;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setUserId(rs.getInt("user_id"));
        booking.setRoomId(rs.getInt("room_id"));
        booking.setBookingDate(rs.getDate("booking_date"));
        booking.setStartTime(rs.getTime("start_time"));
        booking.setEndTime(rs.getTime("end_time"));
        booking.setPurpose(rs.getString("purpose"));
        booking.setStatus(rs.getString("status"));

        int assignedTo = rs.getInt("assigned_to");
        if (rs.wasNull()) {
            booking.setAssignedTo(null);
        } else {
            booking.setAssignedTo(assignedTo);
        }

        booking.setPrepStatus(rs.getString("prep_status"));
        return booking;
    }
}
