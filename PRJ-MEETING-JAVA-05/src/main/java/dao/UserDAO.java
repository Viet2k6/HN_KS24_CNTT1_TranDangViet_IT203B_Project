package dao;

import model.User;
import java.util.List;

public interface UserDAO {
    boolean insert(User user);
    User findById(int id);
    User findByUsername(String username);
    List<User> findAll();
    List<User> findByRole(String role);
    boolean update(User user);
    boolean delete(int id);
}