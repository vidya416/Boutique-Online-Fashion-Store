package com.boutique.controller;

import com.boutique.model.User;
import com.boutique.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// DTOs for requests
class SignupRequest {
    public String username;
    public String email;
    public String password;
    public String phone;
    public String location;
    public String city;
    public String country;
    public String pincode;
}

class LoginRequest {
    private String username;
    private String password;

    // getters and setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ✅ Signup endpoint
    @PostMapping("/signup")
    public ResponseEntity<User> signup(@RequestBody SignupRequest request) {
        User user = new User(
            request.username,
            request.email,
            request.password,
            request.phone,
            request.location,
            request.city,
            request.country,
            request.pincode
        );
        User savedUser = userService.registerUser(user);
        return ResponseEntity.ok(savedUser);
    }


    // ✅ Login endpoint
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody LoginRequest request) {
        User user = userService.loginUser(request.getUsername(), request.getPassword());
        if (user != null) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

}
