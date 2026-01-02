package com.boutique.controller;

import com.boutique.model.User;
import com.boutique.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    // ✅ Get Profile
    @GetMapping("/profile/{username}")
    public ResponseEntity<?> getProfile(@PathVariable String username) {
        User user = userService.getUserByUsername(username);

        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(404).body("User not found");
        }

    }

    // ✅ Update profile
    @PutMapping("/update")
    public ResponseEntity<User> updateProfile(@RequestBody User updatedUser) {
        return ResponseEntity.ok(userService.updateUserProfile(updatedUser));
    }
}
