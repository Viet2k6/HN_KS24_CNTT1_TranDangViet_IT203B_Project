package dao;

import model.BookingDetail;
import java.util.List;

public interface BookingDetailDAO {
    boolean insert(BookingDetail bookingDetail);
    BookingDetail findById(int id);
    List<BookingDetail> findAll();
    List<BookingDetail> findByBookingId(int bookingId);
    boolean update(BookingDetail bookingDetail);
    boolean delete(int id);
}