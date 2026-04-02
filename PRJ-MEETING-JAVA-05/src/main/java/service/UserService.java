package service;

import dao.UserDAO;
import dao.impl.UserDAOImpl;
import model.User;
import util.PasswordHash;

import java.util.List;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    public boolean createSupportAccount(String username, String password, String fullName, String email, String phone) {
        User existedUser = userDAO.findByUsername(username);
        if (existedUser != null) {
            return false;
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(PasswordHash.hashPassword(password));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRole("SUPPORT");
        user.setStatus("ACTIVE");

        return userDAO.insert(user);
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public List<User> getUsersByRole(String role) {
        return userDAO.findByRole(role);
    }

    public User getUserById(int id) {
        return userDAO.findById(id);
    }

    public boolean updateProfile(User user) {
        return userDAO.update(user);
    }

    public boolean updateUserStatus(int userId, String status) {
        User user = userDAO.findById(userId);
        if (user != null) {
            user.setStatus(status);
            return userDAO.update(user);
        }
        return false;
    }
}
