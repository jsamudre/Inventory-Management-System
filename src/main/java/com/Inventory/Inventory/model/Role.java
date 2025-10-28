package com.Inventory.Inventory.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Role name should always be unique (e.g., ADMIN, USER, DEALER)
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    // ✅ Optional: short description (for future dashboard use)
    private String description;

    // ✅ Default Constructor
    public Role() {}

    // ✅ Parameterized Constructors
    public Role(String name) {
        this.name = name;
    }

    public Role(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Role(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // ---------------------------------Getters and Setters ------------------------------------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}