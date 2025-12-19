package com.example.ICT_final_assingments.controller;

import com.example.ICT_final_assingments.dto.UserRegisterDTO;
import com.example.ICT_final_assingments.model.User;
import com.example.ICT_final_assingments.repository.UserRepository;
import com.example.ICT_final_assingments.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // Change this import
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public String register(@RequestBody UserRegisterDTO userRegisterDTO) {
        if(userRepository.findByUsername(userRegisterDTO.getUsername()) != null) {
            return "User already exists";
        }

        User user = new User();
        user.setUsername(userRegisterDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userRegisterDTO.getPassword())); // Encode password

        userRepository.save(user);
        return "Register successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody UserRegisterDTO userRegisterDTO) {
        User user = userRepository.findByUsername(userRegisterDTO.getUsername());

        if(user == null || !passwordEncoder.matches(userRegisterDTO.getPassword(), user.getPassword())) {
            return "Invalid username or password";
        }

        return jwtService.genrateToken(user.getUsername());
    }
}