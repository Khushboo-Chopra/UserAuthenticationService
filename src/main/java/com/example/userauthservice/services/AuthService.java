package com.example.userauthservice.services;

import com.example.userauthservice.clients.KafkaProducerClient;
import com.example.userauthservice.dtos.EmailDto;
import com.example.userauthservice.exceptions.IncorrectPasswordException;
import com.example.userauthservice.exceptions.UserAlreadyExistException;
import com.example.userauthservice.exceptions.UserNotRegisteredException;
import com.example.userauthservice.models.Role;
import com.example.userauthservice.models.Session;
import com.example.userauthservice.models.State;
import com.example.userauthservice.models.User;
import com.example.userauthservice.repos.RoleRepo;
import com.example.userauthservice.repos.SessionRepo;
import com.example.userauthservice.repos.UserRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class AuthService implements IAuthService {
    @Autowired
    private RoleRepo roleRepo;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private SessionRepo sessionRepo;

    @Autowired
    private SecretKey secretKey;

    @Autowired
    private KafkaProducerClient kafkaProducerClient;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public User signup(String name, String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isPresent()) {
            throw new UserAlreadyExistException("Please try different email id");
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(bCryptPasswordEncoder.encode(password));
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

        EmailDto emailDto = new EmailDto();
        emailDto.setTo(email);
        emailDto.setSubject("Welcome to MeRniFy");
        emailDto.setBody("Have a good day!");
        emailDto.setFrom("loveyouresteem@gmail.com");
        try {

            //putting a message into kafka
            kafkaProducerClient.sendMessage("signup", objectMapper.writeValueAsString(emailDto));

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return userRepo.save(user);
    }

    @Override
    public Pair<User, String> login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new UserNotRegisteredException("Please register first");
        }
        User user = userOptional.get();
        // if (!user.getPassword().equals(password)) {
        if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new IncorrectPasswordException("Wrong password");
        }
//Generating JWT Token


//    String message = "{\n" +
//            "  \"email\": \"anurag@gmail.com\",\n" +
//            "  \"roles\": [\n" +
//            "    \"instructor\",\n" +
//            "    \"buddy\"\n" +
//            "  ],\n" +
//            "  \"expirationDate\": \"2ndApril2026\"\n" +
//            "}";
//
//    byte[] content = message.getBytes(StandardCharsets.UTF_8);

        Map<String, Object> claims = new HashMap<>();
        claims.put("user_id", user.getId());
        List<String> roles = new ArrayList<>();
        for (Role role : user.getRoles()) {
            roles.add(role.getValue());
        }
        claims.put("roles", roles);

        Long currentTime = System.currentTimeMillis();
        claims.put("iat", currentTime);
        claims.put("exp", currentTime + 100000);
        claims.put("issuer", "khushboo");

//        MacAlgorithm algorithm = Jwts.SIG.HS256;
//        SecretKey secretKey = algorithm.key().build();

        String token = Jwts.builder().claims(claims).signWith(secretKey).compact();

        Session s = new Session();
        s.setUser(user);
        s.setToken(token);
        s.setState(State.ACTIVE);
        sessionRepo.save(s);

        return new Pair<>(user, token);
    }

    public Boolean validateToken(String token) {
        Optional<Session> sessionOptional = sessionRepo.findByToken(token);

        if (sessionOptional.isEmpty()) {
            return false;
        }
        Session session = sessionOptional.get();

        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseSignedClaims(token).getPayload();

        Long expiry = (Long) claims.get("exp");
        Long currentTime = System.currentTimeMillis();

        if (expiry <= currentTime) {
            System.out.println("Your token has expired");
            session.setState(State.INACTIVE);
            sessionRepo.save(session);
            return false;
        }
        return true;

    }

}
