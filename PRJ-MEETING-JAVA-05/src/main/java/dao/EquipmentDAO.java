package dao;

import model.Equipment;
import java.util.List;

public interface EquipmentDAO {
    boolean insert(Equipment equipment);
    Equipment findById(int id);
    List<Equipment> findAll();
    boolean update(Equipment equipment);
    boolean updateAvailableQuantity(int equipmentId, int availableQuantity);
    boolean delete(int id);
}