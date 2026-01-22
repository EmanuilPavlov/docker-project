package com.example.demo.controllers;

import com.example.demo.constants.Messages;
import com.example.demo.models.User;
import com.example.demo.services.InternalFileClient;
import com.example.demo.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
public class UserController {
    private final UserService userService;
    private final InternalFileClient internalFileClient;
    @Autowired
    public UserController(UserService userService, InternalFileClient internalFileClient) {
        this.userService = userService;
        this.internalFileClient = internalFileClient;
    }
    @GetMapping("/users/{id}")
    @ResponseStatus(HttpStatus.OK)
    public User saveText(@PathVariable Long id) {
        User user = userService.getUserById(id).orElseThrow(() -> new RuntimeException("User not found"));
        internalFileClient.save(Messages.message(user.getUsername()));
        return user;
    }

}
