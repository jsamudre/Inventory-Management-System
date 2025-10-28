package com.Inventory.Inventory.repository;

import com.Inventory.Inventory.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Custom method to find role by name
    Role findByName(String name);
}
