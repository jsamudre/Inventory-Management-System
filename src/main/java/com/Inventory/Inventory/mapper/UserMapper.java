package com.Inventory.Inventory.mapper;

import com.Inventory.Inventory.dto.UserDTO;
import com.Inventory.Inventory.model.Role;
import com.Inventory.Inventory.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    // Entity → DTO
    @Mapping(target = "role", source = "role.name")
    UserDTO toUserDTO(User user);

    // DTO → Entity
    @Mapping(target = "role", expression = "java(mapRole(userDTO.getRole()))")
    User toUserEntity(UserDTO userDTO);

    // Helper: converts role name string to Role object
    default Role mapRole(String roleName) {
        if (roleName == null || roleName.isBlank()) return null;
        Role role = new Role();
        role.setName(roleName.toUpperCase());
        return role;
    }
}