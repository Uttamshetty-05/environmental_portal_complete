package com.uttam.environmental_portal.environmental_portal_backend;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
@Validated
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // ==========================
    // ADMIN - Get All Users
    // ==========================
    @GetMapping("/admin/all")
    public ResponseEntity<List<User>> getAllUsersForAdmin() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // ==========================
    // ADMIN - Delete User
    // ==========================
    @DeleteMapping("/admin/delete/{id}")
public ResponseEntity<String> deleteUserByAdmin(@PathVariable Long id) {

    System.out.println("========== DELETE API CALLED ==========");
    System.out.println("Deleting user: " + id);

    userRepository.deleteById(id);

    return ResponseEntity.ok("Deleted");
}

    // ==========================
    // Get User By ID
    // ==========================
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {

        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // ==========================
    // Create User
    // ==========================
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {

        User savedUser = userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    // ==========================
    // Update User
    // ==========================
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody User updatedUser) {

        return userRepository.findById(id).map(user -> {

            user.setUsername(updatedUser.getUsername());
            user.setEmail(updatedUser.getEmail());

            User savedUser = userRepository.save(user);

            return ResponseEntity.ok(savedUser);

        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // ==========================
    // User Profile
    // ==========================
    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(Authentication authentication) {

        String email = authentication.getName();

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        User user = optionalUser.get();

        Map<String, Object> profile = new HashMap<>();
        profile.put("id", user.getId());
        profile.put("username", user.getUsername());
        profile.put("email", user.getEmail());
        profile.put("role", user.getRole());

        return ResponseEntity.ok(profile);
    }

    // ==========================
    // Update Profile
    // ==========================
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            Authentication authentication,
            @Valid @RequestBody User updatedUser) {

        String email = authentication.getName();

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }

        User user = optionalUser.get();

        user.setUsername(updatedUser.getUsername());
        user.setEmail(updatedUser.getEmail());

        userRepository.save(user);

        return ResponseEntity.ok("Profile Updated Successfully");
    }
}