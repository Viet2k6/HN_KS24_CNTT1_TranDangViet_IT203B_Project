package service;

import dao.UserDAO;
import dao.impl.UserDAOImpl;
import model.User;
import util.PasswordHash;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAOImpl();
    }

    public boolean registerEmployee(String username, String password, String fullName, String email, String phone) {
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
        user.setRole("EMPLOYEE");
        user.setStatus("ACTIVE");

        return userDAO.insert(user);
    }

    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);

        if (user == null) {
            return null;
        }

        boolean check = PasswordHash.checkPassword(password, user.getPasswordHash());
        if (check) {
            return user;
        }

        return null;
    }
}