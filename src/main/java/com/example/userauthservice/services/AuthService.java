package com.example.userauthservice.services;

import com.example.userauthservice.exceptions.IncorrectPasswordException;
import com.example.userauthservice.exceptions.UserAlreadyExistException;
import com.example.userauthservice.exceptions.UserNotRegisteredException;
import com.example.userauthservice.models.Role;
import com.example.userauthservice.models.State;
import com.example.userauthservice.models.User;
import com.example.userauthservice.repos.RoleRepo;
import com.example.userauthservice.repos.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class AuthService implements IAuthService {
    @Autowired
    private RoleRepo roleRepo;
    @Autowired
    private UserRepo userRepo;

    @Override
    public User signup(String name, String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isPresent()) {
            throw new UserAlreadyExistException("Please try different email id");
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        user.setState(State.ACTIVE);
        Optional<Role> roleOptional = roleRepo.findByValue("NON_ADMIN");
        if (roleOptional.isEmpty()) {
            Role role = new Role();
            role.setValue("NON_ADMIN");
            role.setCreatedAt((new Date()));
            role.setUpdatedAt((new Date()));
            role.setState(State.ACTIVE);
            roleRepo.save(role);
        }
        Role role = roleRepo.findByValue("NON_ADMIN").get();
        List<Role> existingRoles = user.getRoles();
        existingRoles.add(role);
        user.setRoles(existingRoles);
        return userRepo.save(user);
    }

    @Override
    public User login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new UserNotRegisteredException("Please register first");
        }
        User user = userOptional.get();
        if (!user.getPassword().equals(password)) {
            throw new IncorrectPasswordException("Wrong password");
        }


        return user;
    }
}
