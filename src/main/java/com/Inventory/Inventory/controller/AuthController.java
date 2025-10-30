package com.Inventory.Inventory.controller;

import com.Inventory.Inventory.dto.AuthResponseDTO;
import com.Inventory.Inventory.dto.LoginRequestDTO;
import com.Inventory.Inventory.model.*;
import com.Inventory.Inventory.repository.*;
import com.Inventory.Inventory.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DealerRepository dealerRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          DealerRepository dealerRepository,
                          CustomerRepository customerRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.dealerRepository = dealerRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail()).orElse(null);
        if (user == null)
            return ResponseEntity.badRequest().body("Invalid email or user not found.");

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
            return ResponseEntity.badRequest().body("Incorrect password.");

        String role = user.getRole() != null ? user.getRole().getName() : "USER";
        String token = jwtUtil.generateToken(user.getEmail(), role);

        return ResponseEntity.ok(new AuthResponseDTO(token, role));
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        // Check for existing email
        if (userRepository.findByEmail(user.getEmail()).isPresent())
            return ResponseEntity.badRequest().body("Email already exists.");

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Assign role
        Role role = (user.getRole() != null && user.getRole().getName() != null)
                ? roleRepository.findByName(user.getRole().getName().toUpperCase())
                : roleRepository.findByName("USER");

        if (role == null)
            role = roleRepository.save(new Role("USER"));

        user.setRole(role);
        User savedUser = userRepository.save(user);

        // Save to specific table based on role
        switch (role.getName().toUpperCase()) {
            case "DEALER" -> {
                Dealer dealer = new Dealer();
                dealer.setCompanyName("Default Dealer Company");
                dealer.setGstNumber("GST12345");
                dealer.setUser(savedUser);
                dealerRepository.save(dealer);
            }
            case "CUSTOMER" -> {
                Customer customer = new Customer();
                customer.setAddress("Default Address");
                customer.setContactNumber("0000000000");
                customer.setUser(savedUser);
                customerRepository.save(customer);
            }
            case "ADMIN" -> {
                // Optionally handle admin-related data here in future
            }
        }

        return ResponseEntity.ok("User registered successfully with role: " + role.getName());
    }
}