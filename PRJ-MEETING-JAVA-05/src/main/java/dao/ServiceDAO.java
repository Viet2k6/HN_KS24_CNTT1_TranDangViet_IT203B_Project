package dao;

import model.Service;
import java.util.List;

public interface ServiceDAO {
    boolean insert(Service service);
    Service findById(int id);
    List<Service> findAll();
    boolean update(Service service);
    boolean delete(int id);
}