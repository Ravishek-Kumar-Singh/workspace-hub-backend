package com.example.demo.controller;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Put this in: src/main/java/com/example/demo/controller/AuthController.java
 */

import org.springframework.web.bind.annotation.CrossOrigin;
// ... your other imports ...

@CrossOrigin(origins = "http://localhost:5173") // Add this line!
@RestController

@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 1. ENDPOINT: Register a new user
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody AuthRequest authRequest) {

        // Check if username is already taken
        if (userRepository.findByUsername(authRequest.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Username is already taken!");
        }

        // Create new user
        User user = new User();
        user.setUsername(authRequest.getUsername());
        // ENCRYPT the password before saving to database!
        user.setPassword(passwordEncoder.encode(authRequest.getPassword()));

        // Assign a default role of "ROLE_EMPLOYEE" to new users
        Role defaultRole = roleRepository.findByName("ROLE_EMPLOYEE")
                .orElseGet(() -> {
                    // If the role doesn't exist in the DB yet, create it.
                    Role newRole = new Role();
                    newRole.setName("ROLE_EMPLOYEE");
                    return roleRepository.save(newRole);
                });

        user.setRoles(Collections.singleton(defaultRole));

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }

    // 2. ENDPOINT: Log in and get a JWT
    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthRequest authRequest) throws Exception {

        try {
            // Spring Security checks the username and password against the database here
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new Exception("Incorrect username or password", e);
        }

        // If login is successful, generate the JWT token
        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
        final String jwt = jwtUtil.generateToken(userDetails);

        // Return the token as a JSON response
        Map<String, String> response = new HashMap<>();
        response.put("jwt", jwt);

        return ResponseEntity.ok(response);
    }
}