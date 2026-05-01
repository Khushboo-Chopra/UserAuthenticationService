package com.example.userauthservice.utils.mappers;

import com.example.userauthservice.dtos.UserDto;
import com.example.userauthservice.models.User;

public class UserDtoMapper {

    public static UserDto from(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setRoles(user.getRoles());
        userDto.setEmail(user.getEmail());
        return userDto;

    }

    public static User from(UserDto userDto) {
        User user = new User();
        user.setEmail(userDto.getEmail());
        user.setName(userDto.getName());
        //user.setRoles(user.getRoles());
        //user.setEmail(user.getEmail());
        return user;

    }


}
