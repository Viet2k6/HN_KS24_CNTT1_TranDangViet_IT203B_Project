package dao;

import model.Booking;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface BookingDAO {
    boolean insert(Booking booking);
    int insertAndGetId(Booking booking);
    Booking findById(int id);
    List<Booking> findAll();
    List<Booking> findByUserId(int userId);
    List<Booking> findByAssignedTo(int supportId);
    List<Booking> findConflictingBookings(int roomId, Date date, Time startTime, Time endTime);
    boolean update(Booking booking);
    boolean delete(int id);
}
