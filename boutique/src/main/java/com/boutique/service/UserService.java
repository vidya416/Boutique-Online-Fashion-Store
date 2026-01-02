package com.boutique.service;

import com.boutique.model.User;

public interface UserService {
    User registerUser(User user);
    User loginUser(String usernameOrEmail, String password);
    User getUserByUsername(String username);
    User getUserProfile(String username);
    User updateUserProfile(User updatedUser);

}
