package dao;

import model.Room;
import java.util.List;

public interface RoomDAO {
    boolean insert(Room room);
    Room findById(int id);
    Room findByName(String roomName);
    List<Room> findAll();
    List<Room> findAvailableRooms(java.sql.Date date, java.sql.Time startTime, java.sql.Time endTime);
    boolean update(Room room);
    boolean delete(int id);
}