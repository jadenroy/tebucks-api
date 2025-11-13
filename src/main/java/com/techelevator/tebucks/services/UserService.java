package com.techelevator.tebucks.services;

import com.techelevator.tebucks.dao.UserDao;
import com.techelevator.tebucks.model.RegisterUserDto;
import com.techelevator.tebucks.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    // Get all users
    public List<User> getAllUsers() {
        return userDao.getUsers();
    }

    // Get user by id
    public User getUserById(int id) {
        return userDao.getUserById(id);
    }

    // Create new user
    public User createUser(RegisterUserDto dto) {
        return userDao.createUser(dto);
    }

    // Get user by username
    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }
}
