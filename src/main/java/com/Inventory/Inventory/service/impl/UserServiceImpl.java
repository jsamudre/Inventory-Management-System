package com.Inventory.Inventory.service.impl;

import com.Inventory.Inventory.dto.UserDTO;
import com.Inventory.Inventory.mapper.UserMapper;
import com.Inventory.Inventory.model.Role;
import com.Inventory.Inventory.model.User;
import com.Inventory.Inventory.repository.RoleRepository;
import com.Inventory.Inventory.repository.UserRepository;
import com.Inventory.Inventory.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           UserMapper userMapper,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a new user
    @Override
    public UserDTO createUser(UserDTO userDTO) {
        Optional<User> existingUser = userRepository.findByEmail(userDTO.getEmail());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("User already exists with email: " + userDTO.getEmail());
        }

        String roleName = (userDTO.getRole() == null || userDTO.getRole().isBlank())
                ? "USER"
                : userDTO.getRole();

        Role role = roleRepository.findByName(roleName);
        if (role == null) {
            throw new IllegalArgumentException("Invalid or missing role: " + roleName +
                    ". Please create this role first in /api/roles.");
        }

        User user = userMapper.toUserEntity(userDTO);
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setRole(role);

        User savedUser = userRepository.save(user);
        return userMapper.toUserDTO(savedUser);
    }

    // Update user details
    @Override
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        existingUser.setUsername(userDTO.getUsername());
        existingUser.setEmail(userDTO.getEmail());
        existingUser.setMobileNo(userDTO.getMobileNo());
        existingUser.setAddress(userDTO.getAddress());
        existingUser.setStatus(userDTO.getStatus());

        if (userDTO.getPassword() != null && !userDTO.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }

        if (userDTO.getRole() != null && !userDTO.getRole().isBlank()) {
            Role role = roleRepository.findByName(userDTO.getRole());
            if (role == null) {
                throw new IllegalArgumentException("Invalid role: " + userDTO.getRole());
            }
            existingUser.setRole(role);
        }

        User updatedUser = userRepository.save(existingUser);
        return userMapper.toUserDTO(updatedUser);
    }

    // Get user by ID
    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return userMapper.toUserDTO(user);
    }

    // Get all users
    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toUserDTO)
                .collect(Collectors.toList());
    }

    // Delete user by ID
    @Override
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}