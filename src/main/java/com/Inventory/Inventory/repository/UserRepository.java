package com.Inventory.Inventory.repository;

import com.Inventory.Inventory.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Custom method to find user by email (returns Optional for safety)
    Optional<User> findByEmail(String email);
}