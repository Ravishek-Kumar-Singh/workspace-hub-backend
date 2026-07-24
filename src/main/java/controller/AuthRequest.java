package com.example.demo.controller;

import lombok.Data;

/**
 * Put this in: src/main/java/com/example/demo/controller/AuthRequest.java
 *
 * This is a Data Transfer Object (DTO). It represents the JSON payload
 * that the React frontend will send when a user tries to log in or register.
 */
@Data
public class AuthRequest {
    private String username;
    private String password;
}