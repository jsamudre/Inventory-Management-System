package com.Inventory.Inventory.controller;

import com.Inventory.Inventory.dto.AuthResponseDTO;
import com.Inventory.Inventory.dto.LoginRequestDTO;
import com.Inventory.Inventory.model.Role;
import com.Inventory.Inventory.model.User;
import com.Inventory.Inventory.repository.RoleRepository;
import com.Inventory.Inventory.repository.UserRepository;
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
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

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

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent())
            return ResponseEntity.badRequest().body("Email already exists.");

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        Role role = (user.getRole() != null && user.getRole().getName() != null)
                ? roleRepository.findByName(user.getRole().getName().toUpperCase())
                : roleRepository.findByName("USER");

        if (role == null)
            role = roleRepository.save(new Role("USER"));

        user.setRole(role);
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully with role: " + role.getName());
    }
}