package service;

import dao.EquipmentDAO;
import dao.impl.EquipmentDAOImpl;
import model.Equipment;

import java.util.List;

public class EquipmentService {
    private final EquipmentDAO equipmentDAO;

    public EquipmentService() {
        this.equipmentDAO = new EquipmentDAOImpl();
    }

    public boolean addEquipment(String equipmentName, int totalQuantity, int availableQuantity, String status) {
        if (totalQuantity < 0 || availableQuantity < 0 || availableQuantity > totalQuantity) {
            return false;
        }

        Equipment equipment = new Equipment();
        equipment.setEquipmentName(equipmentName);
        equipment.setTotalQuantity(totalQuantity);
        equipment.setAvailableQuantity(availableQuantity);
        equipment.setStatus(status);

        return equipmentDAO.insert(equipment);
    }

    public List<Equipment> getAllEquipments() {
        return equipmentDAO.findAll();
    }

    public Equipment getEquipmentById(int id) {
        return equipmentDAO.findById(id);
    }

    public boolean updateAvailableQuantity(int equipmentId, int availableQuantity) {
        Equipment equipment = equipmentDAO.findById(equipmentId);

        if (equipment == null) {
            return false;
        }

        if (availableQuantity < 0 || availableQuantity > equipment.getTotalQuantity()) {
            return false;
        }

        return equipmentDAO.updateAvailableQuantity(equipmentId, availableQuantity);
    }

    public boolean deleteEquipment(int id) {
        return equipmentDAO.delete(id);
    }
}