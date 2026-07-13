package com.example.userauthservice.dtos;

import com.example.userauthservice.models.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserDto {
    private Long id;
    private String name;
    private String email;
    //private List<Role> roles;

}
