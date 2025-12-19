package com.example.ICT_final_assingments.controller;

import com.example.ICT_final_assingments.model.Product;
import com.example.ICT_final_assingments.model.User;
import com.example.ICT_final_assingments.repository.ProductRepository;
import com.example.ICT_final_assingments.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ViewController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDetailsService userDetailsService;

    // GET: Show login page
    @GetMapping("/login")
    public String showLoginPage(@RequestParam(required = false) String error,
                                @RequestParam(required = false) String success,
                                Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password!");
        }
        if (success != null) {
            model.addAttribute("success", "Registration successful! Please login.");
        }
        return "login";
    }

    // GET: Show signup page
    @GetMapping("/signup")
    public String showSignupPage() {
        return "signup";
    }

    // GET: Show register page (same as signup)
    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    // POST: Handle registration
    @PostMapping("/register")
    public String register(@ModelAttribute User user,
                           @RequestParam String confirmPassword,
                           Model model,
                           HttpSession session) {

        System.out.println("Registration attempt - Username: " + user.getUsername());

        // Check if passwords match
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            return "signup";
        }

        // Check if username already exists
        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already exists!");
            return "signup";
        }

        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email already exists!");
            return "signup";
        }

        try {
            // Encode password before saving
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            // Set default role if not specified
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("USER");
            }

            User savedUser = userRepository.save(user);
            System.out.println("Registration successful - User ID: " + savedUser.getId());

            // Auto-login after registration using Spring Security
            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getUsername());
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);

                // Store user in session
                session.setAttribute("user", savedUser);
                session.setAttribute("username", savedUser.getUsername());
                session.setAttribute("userRole", savedUser.getRole());

                System.out.println("Auto-login successful for: " + savedUser.getUsername());
            } catch (Exception e) {
                System.out.println("Auto-login failed: " + e.getMessage());
                // Continue without auto-login - user can login manually
            }

            return "redirect:/display";

        } catch (Exception e) {
            System.out.println("Registration error: " + e.getMessage());
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "signup";
        }
    }

    // GET: Show product page
    @GetMapping("/product")
    public String showProduct() {
        return "product";
    }

    // GET: Home page
    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        List<Product> books = productRepository.findAll();

        // Get user from Spring Security context if not in session
        User user = (User) session.getAttribute("user");
        if (user == null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                String username = auth.getName();
                user = userRepository.findByUsername(username);
                if (user != null) {
                    session.setAttribute("user", user);
                }
            }
        }

        model.addAttribute("books", books);
        model.addAttribute("totalBooks", books.size());
        model.addAttribute("currentPage", 1);
        model.addAttribute("totalPages", 1);
        model.addAttribute("language", "");
        model.addAttribute("searchQuery", "");
        model.addAttribute("session", session);
        model.addAttribute("user", user);

        return "WEB_Main";
    }

    // GET: Display dashboard (main page after login)
    @GetMapping("/display")
    public String displayDashboard(Model model, HttpSession session) {
        System.out.println("=== VIEWCONTROLLER: Display Dashboard ===");

        // Get authentication from Spring Security
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            System.out.println("User not authenticated, redirecting to login");
            return "redirect:/login";
        }

        String username = auth.getName();
        System.out.println("Authenticated user: " + username);

        User user = userRepository.findByUsername(username);
        if (user == null) {
            System.out.println("User not found in database, redirecting to login");
            return "redirect:/login";
        }

        System.out.println("User found: " + user.getUsername() + ", Role: " + user.getRole());

        // Store user in session
        session.setAttribute("user", user);
        session.setAttribute("username", user.getUsername());
        session.setAttribute("userRole", user.getRole());

        List<Product> books = productRepository.findAll();
        System.out.println("Books found: " + books.size());

        model.addAttribute("user", user);
        model.addAttribute("books", books);
        model.addAttribute("totalBooks", books.size());
        model.addAttribute("session", session);

        System.out.println("Returning display.html template");
        return "display";
    }

    // GET: Logout - Spring Security handles logout, this is just a backup
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        System.out.println("Logging out user via controller");

        // Invalidate session
        session.invalidate();

        // Clear Spring Security context
        SecurityContextHolder.clearContext();

        return "redirect:/login?logout=true";
    }

    @GetMapping("/add")
    public String showAddform(Model model) {
        model.addAttribute("book", new Product()); // or bookDto if using DTO
        return "book-form"; // This returns book-form.html
    }

    @GetMapping("/edit/{id}")
    public String showEditform(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        model.addAttribute("book", product);
        return "book-form"; // This returns book-form.html
    }
}