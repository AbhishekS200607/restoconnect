package com.restoconnect.controller;

import com.restoconnect.dto.JwtResponse;
import com.restoconnect.dto.LoginRequest;
import com.restoconnect.dto.SignUpRequest;
import com.restoconnect.model.User;
import com.restoconnect.repository.UserRepository;
import com.restoconnect.security.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @GetMapping("/test")
    public ResponseEntity<?> test() {
        return ResponseEntity.ok("Auth controller is working");
    }

    @GetMapping("/check-users")
    public ResponseEntity<?> checkUsers() {
        long userCount = userRepository.count();
        if (userCount == 0) {
            return ResponseEntity.ok("No users found in database");
        }
        return ResponseEntity.ok("Found " + userCount + " users in database");
    }

    @PostMapping("/test-login")
    public ResponseEntity<?> testLogin(@RequestBody LoginRequest loginRequest) {
        try {
            // Check if user exists
            User user = userRepository.findByEmail(loginRequest.getEmail()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            // Check password
            boolean passwordMatch = encoder.matches(loginRequest.getPassword(), user.getPassword());
            if (!passwordMatch) {
                return ResponseEntity.badRequest().body("Invalid password");
            }
            
            return ResponseEntity.ok("Login test successful for: " + user.getEmail());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @PostMapping("/simple-login")
    public ResponseEntity<?> simpleLogin(@RequestBody java.util.Map<String, String> request) {
        try {
            String email = request.get("email");
            String password = request.get("password");
            
            if (email == null || password == null) {
                return ResponseEntity.badRequest().body("Email and password are required");
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            if (!encoder.matches(password, user.getPassword())) {
                return ResponseEntity.badRequest().body("Invalid password");
            }
            
            return ResponseEntity.ok(java.util.Map.of(
                "token", "dummy-token",
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole().toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        try {
            // Find user
            User user = userRepository.findByEmail(loginRequest.getEmail()).orElse(null);
            if (user == null) {
                return ResponseEntity.badRequest().body("User not found");
            }
            
            // Check password
            if (!encoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return ResponseEntity.badRequest().body("Invalid password");
            }
            
            // Create UserDetails for JWT
            org.springframework.security.core.userdetails.User userDetails = 
                new org.springframework.security.core.userdetails.User(
                    user.getEmail(), 
                    user.getPassword(), 
                    java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
                );
            
            Authentication auth = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            String jwt = jwtTokenProvider.generateToken(auth);
            return ResponseEntity.ok(new JwtResponse(jwt, user.getId(), user.getFullName(), user.getEmail(), user.getRole()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Login error: " + e.getMessage());
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody SignUpRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity.badRequest().body("Error: Email is already taken!");
        }

        User user = new User(signUpRequest.getFullName(),
                           signUpRequest.getEmail(),
                           encoder.encode(signUpRequest.getPassword()),
                           signUpRequest.getRole());

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully!");
    }
}