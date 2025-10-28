package com.Inventory.Inventory.service;

import com.Inventory.Inventory.dto.UserDTO;
import com.Inventory.Inventory.mapper.UserMapper;
import com.Inventory.Inventory.model.User;
import com.Inventory.Inventory.repository.UserRepository;
import com.Inventory.Inventory.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void testGetUserById() {
        // 🧩 Create dummy user entity
        User user = new User();
        user.setId(1L);
        user.setUsername("Jyotiraditya");
        user.setEmail("jyoti@gmail.com");

        // 🧩 Create corresponding DTO
        UserDTO userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setUsername("Jyotiraditya");
        userDTO.setEmail("jyoti@gmail.com");

        // 🧩 Mock repository + mapper behavior
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toUserDTO(any(User.class))).thenReturn(userDTO);

        // 🧩 Call service
        UserDTO dto = userService.getUserById(1L);

        // 🧩 Assertions
        assertNotNull(dto);
        assertEquals("Jyotiraditya", dto.getUsername());
        verify(userRepository, times(1)).findById(1L);
        verify(userMapper, times(1)).toUserDTO(any(User.class));
    }
}