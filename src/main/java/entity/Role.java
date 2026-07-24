package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Put this in: src/main/java/com/example/demo/entity/Role.java
 */
@Entity
@Table(name = "roles")
@Data
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;
}