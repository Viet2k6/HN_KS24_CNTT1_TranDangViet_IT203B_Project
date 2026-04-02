package dao.impl;

import dao.BookingDetailDAO;
import model.BookingDetail;
import util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDetailDAOImpl implements BookingDetailDAO {

    @Override
    public boolean insert(BookingDetail bookingDetail) {
        String sql = "insert into booking_details(booking_id, equipment_id, service_id, quantity) values (?, ?, ?, ?)";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingDetail.getBookingId());

            if (bookingDetail.getEquipmentId() != null) {
                ps.setInt(2, bookingDetail.getEquipmentId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            if (bookingDetail.getServiceId() != null) {
                ps.setInt(3, bookingDetail.getServiceId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }

            ps.setInt(4, bookingDetail.getQuantity());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi thêm chi tiết đặt phòng: " + e.getMessage());
        }
        return false;
    }

    @Override
    public BookingDetail findById(int id) {
        String sql = "select * from booking_details where detail_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBookingDetail(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi tìm chi tiết đặt phòng theo ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<BookingDetail> findAll() {
        List<BookingDetail> list = new ArrayList<>();
        String sql = "select * from booking_details";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapBookingDetail(rs));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy danh sách chi tiết đặt phòng: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<BookingDetail> findByBookingId(int bookingId) {
        List<BookingDetail> list = new ArrayList<>();
        String sql = "select * from booking_details where booking_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBookingDetail(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi lấy chi tiết của đặt phòng: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean update(BookingDetail bookingDetail) {
        String sql = "update booking_details set booking_id = ?, equipment_id = ?, service_id = ?, quantity = ? where detail_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingDetail.getBookingId());

            if (bookingDetail.getEquipmentId() != null) {
                ps.setInt(2, bookingDetail.getEquipmentId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }

            if (bookingDetail.getServiceId() != null) {
                ps.setInt(3, bookingDetail.getServiceId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }

            ps.setInt(4, bookingDetail.getQuantity());
            ps.setInt(5, bookingDetail.getDetailId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi cập nhật chi tiết đặt phòng: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        String sql = "delete from booking_details where detail_id = ?";

        try (Connection conn = JDBCConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi SQL khi xóa chi tiết đặt phòng: " + e.getMessage());
        }
        return false;
    }

    private BookingDetail mapBookingDetail(ResultSet rs) throws SQLException {
        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setDetailId(rs.getInt("detail_id"));
        bookingDetail.setBookingId(rs.getInt("booking_id"));

        int equipmentId = rs.getInt("equipment_id");
        if (rs.wasNull()) {
            bookingDetail.setEquipmentId(null);
        } else {
            bookingDetail.setEquipmentId(equipmentId);
        }

        int serviceId = rs.getInt("service_id");
        if (rs.wasNull()) {
            bookingDetail.setServiceId(null);
        } else {
            bookingDetail.setServiceId(serviceId);
        }

        bookingDetail.setQuantity(rs.getInt("quantity"));
        return bookingDetail;
    }
}
