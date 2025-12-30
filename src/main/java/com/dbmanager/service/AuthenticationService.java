package com.dbmanager.service;

import com.dbmanager.dao.UserDAO;
import com.dbmanager.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

public class AuthenticationService {
    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    public User authenticate(String username, String password) throws SQLException {
        User user = userDAO.findByUsername(username);

        if (user != null && user.isActive() && BCrypt.checkpw(password, user.getPasswordHash())) {
            return user;
        }

        return null;
    }

    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(10));
    }

    public boolean verifyPassword(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}
