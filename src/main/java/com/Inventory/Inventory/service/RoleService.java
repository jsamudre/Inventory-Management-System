package com.Inventory.Inventory.service;

import com.Inventory.Inventory.model.Role;
import java.util.List;

public interface RoleService {

    Role saveRole(Role role);
    List<Role> getAllRoles();
    Role findByName(String name);
}