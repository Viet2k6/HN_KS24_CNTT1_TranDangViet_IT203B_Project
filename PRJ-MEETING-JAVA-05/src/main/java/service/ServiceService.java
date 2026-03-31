package service;

import dao.ServiceDAO;
import dao.impl.ServiceDAOImpl;
import model.Service;

import java.util.List;

public class ServiceService {
    private ServiceDAO serviceDAO;

    public ServiceService() {
        this.serviceDAO = new ServiceDAOImpl();
    }

    public boolean addService(Service service) {
        return serviceDAO.insert(service);
    }

    public List<Service> getAllServices() {
        return serviceDAO.findAll();
    }

    public Service getServiceById(int id) {
        return serviceDAO.findById(id);
    }

    public boolean updateService(Service service) {
        return serviceDAO.update(service);
    }

    public boolean deleteService(int id) {
        return serviceDAO.delete(id);
    }
}