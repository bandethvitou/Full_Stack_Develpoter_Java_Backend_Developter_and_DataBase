package com.example.ICT_final_assingments.controller;

import com.example.ICT_final_assingments.dto.UserRegisterDTO;
import com.example.ICT_final_assingments.model.User;
import com.example.ICT_final_assingments.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/web")
public class WebAuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    // Show login form - THIS HANDLES GET /web/login
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    // Handle login form submission - THIS HANDLES POST /web/login
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session) {

        System.out.println("=== LOGIN ATTEMPT via /web/login ===");
        System.out.println("Username: " + username);

        User user = userRepository.findByUsername(username);

        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            // Login successful

            // Manually authenticate with Spring Security
            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                SecurityContextHolder.getContext().setAuthentication(authToken);

                // Store user in session
                session.setAttribute("user", user);
                session.setAttribute("username", user.getUsername());
                session.setAttribute("userRole", user.getRole());

                System.out.println("Login successful for: " + username);
                System.out.println("Redirecting to /display");
                return "redirect:/display";

            } catch (Exception e) {
                System.out.println("Authentication error: " + e.getMessage());
                return "redirect:/login?error=Authentication+failed";
            }

        } else {
            // Login failed
            System.out.println("Login failed for: " + username);
            return "redirect:/login?error=Invalid+username+or+password";
        }
    }

    // Keep registration if needed
    @PostMapping("/register")
    public String register(@ModelAttribute("user") UserRegisterDTO userRegisterDTO, HttpSession session) {
        // Check password match
        if (!userRegisterDTO.getPassword().equals(userRegisterDTO.getConfirmPassword())) {
            session.setAttribute("error", "Passwords do not match");
            return "redirect:/web/signup";
        }

        // Check if user already exists
        if(userRepository.findByUsername(userRegisterDTO.getUsername()) != null) {
            session.setAttribute("error", "Username already exists");
            return "redirect:/web/signup";
        }

        // Create new user
        User user = new User();
        user.setUsername(userRegisterDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userRegisterDTO.getPassword()));
        user.setRole("USER"); // Set default role

        userRepository.save(user);
        session.setAttribute("success", "Registration successful! Please login.");
        return "redirect:/login";
    }

    // Add logout endpoint
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        SecurityContextHolder.clearContext();
        return "redirect:/login?logout=true";
    }
}