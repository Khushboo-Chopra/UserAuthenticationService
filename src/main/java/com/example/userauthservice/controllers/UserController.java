package com.example.userauthservice.controllers;

import com.example.userauthservice.dtos.UserDto;
import com.example.userauthservice.models.User;
import com.example.userauthservice.services.UserService;
import com.example.userauthservice.utils.mappers.UserDtoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return UserDtoMapper.from(user);
    }

    @PostMapping
    public UserDto createUser(@RequestBody UserDto userDto) {
        User input = UserDtoMapper.from(userDto);
        User response = userService.saveUser(input);

        return UserDtoMapper.from(response);

    }


}
