package com.Inventory.Inventory.config;

import com.Inventory.Inventory.model.Role;
import com.Inventory.Inventory.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataLoader(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        addRoleIfMissing("ADMIN");
        addRoleIfMissing("DEALER");
        addRoleIfMissing("CUSTOMER");
        addRoleIfMissing("USER");
        System.out.println("Default roles loaded successfully.");
    }

    private void addRoleIfMissing(String roleName) {
        if (roleRepository.findByName(roleName) == null) {
            roleRepository.save(new Role(roleName));
        }
    }
}