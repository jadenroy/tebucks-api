package com.techelevator.tebucks.controller;

import com.techelevator.tebucks.dao.UserDao;
import com.techelevator.tebucks.model.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("isAuthenticated()")
@RequestMapping("/api/users")
public class UserController {

    private final UserDao userDao;

    public UserController(UserDao userDao) {
        this.userDao = userDao;
    }

    @GetMapping
    public List<User> listAllUsers() {
        return userDao.getUsers();
    }
}

