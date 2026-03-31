package service;

import dao.RoomDAO;
import dao.impl.RoomDAOImpl;
import model.Room;

import java.util.List;

public class RoomService {
    private final RoomDAO roomDAO;

    public RoomService() {
        this.roomDAO = new RoomDAOImpl();
    }

    public boolean addRoom(String roomName, int capacity, String location, String status) {
        Room existedRoom = roomDAO.findByName(roomName);
        if (existedRoom != null) {
            return false;
        }

        Room room = new Room();
        room.setRoomName(roomName);
        room.setCapacity(capacity);
        room.setLocation(location);
        room.setStatus(status);

        return roomDAO.insert(room);
    }

    public List<Room> getAllRooms() {
        return roomDAO.findAll();
    }

    public Room getRoomById(int id) {
        return roomDAO.findById(id);
    }

    public boolean updateRoom(int roomId, String roomName, int capacity, String location, String status) {
        Room room = roomDAO.findById(roomId);
        if (room == null) {
            return false;
        }

        room.setRoomName(roomName);
        room.setCapacity(capacity);
        room.setLocation(location);
        room.setStatus(status);

        return roomDAO.update(room);
    }

    public boolean deleteRoom(int roomId) {
        Room room = roomDAO.findById(roomId);
        if (room == null) {
            return false;
        }

        return roomDAO.delete(roomId);
    }
}