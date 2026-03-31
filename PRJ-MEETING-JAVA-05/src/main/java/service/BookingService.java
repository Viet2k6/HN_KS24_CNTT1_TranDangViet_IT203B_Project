package service;

import dao.BookingDAO;
import dao.BookingDetailDAO;
import dao.RoomDAO;
import dao.impl.BookingDAOImpl;
import dao.impl.BookingDetailDAOImpl;
import dao.impl.RoomDAOImpl;
import model.Booking;
import model.BookingDetail;
import model.Room;

import java.sql.Date;
import java.sql.Time;
import java.util.List;

public class BookingService {
    private final BookingDAO bookingDAO;
    private final BookingDetailDAO bookingDetailDAO;
    private final RoomDAO roomDAO;

    public BookingService() {
        this.bookingDAO = new BookingDAOImpl();
        this.bookingDetailDAO = new BookingDetailDAOImpl();
        this.roomDAO = new RoomDAOImpl();
    }

    public List<Room> getAvailableRooms(Date date, Time startTime, Time endTime) {
        return roomDAO.findAvailableRooms(date, startTime, endTime);
    }


    public boolean createBooking(Booking booking, List<BookingDetail> details) {

        List<Booking> conflicts = bookingDAO.findConflictingBookings(
                booking.getRoomId(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime()
        );

        if (!conflicts.isEmpty()) {
            System.err.println("Phát hiện xung đột! Phòng đã được đặt trong khoảng thời gian này");
            return false;
        }

        booking.setStatus("PENDING");
        int bookingId = bookingDAO.insertAndGetId(booking);

        if (bookingId > 0) {
            if (details != null && !details.isEmpty()) {
                for (BookingDetail detail : details) {
                    detail.setBookingId(bookingId);
                    bookingDetailDAO.insert(detail);
                }
            }
            return true;
        }

        return false;
    }

    public List<Booking> getAllBookings() {
        return bookingDAO.findAll();
    }

    public List<Booking> getBookingsByUserId(int userId) {
        return bookingDAO.findByUserId(userId);
    }

    public Booking getBookingById(int id) {
        return bookingDAO.findById(id);
    }

    public List<BookingDetail> getBookingDetailsByBookingId(int bookingId) {
        return bookingDetailDAO.findByBookingId(bookingId);
    }

    public boolean updateBookingStatus(int bookingId, String status) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null) {
            booking.setStatus(status);
            return bookingDAO.update(booking);
        }
        return false;
    }

    public boolean approveAndAssign(int bookingId, int supportId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null) {
            booking.setStatus("APPROVED");
            booking.setAssignedTo(supportId);
            booking.setPrepStatus("PREPARING");
            return bookingDAO.update(booking);
        }
        return false;
    }

    public boolean assignSupport(int bookingId, int supportId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null) {
            booking.setAssignedTo(supportId);
            booking.setPrepStatus("PREPARING");
            return bookingDAO.update(booking);
        }
        return false;
    }

    public List<Booking> getBookingsBySupportId(int supportId) {
        return bookingDAO.findByAssignedTo(supportId);
    }

    public boolean updatePrepStatus(int bookingId, String prepStatus) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null) {
            booking.setPrepStatus(prepStatus);
            return bookingDAO.update(booking);
        }
        return false;
    }

    public boolean cancelBooking(int bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking != null && !"CANCELLED".equals(booking.getStatus())) {
            booking.setStatus("CANCELLED");
            return bookingDAO.update(booking);
        }
        return false;
    }
}
