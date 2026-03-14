package com.incture.commercehub.service;

import com.incture.commercehub.dto.request.LoginRequest;
import com.incture.commercehub.dto.request.RegisterRequest;
import com.incture.commercehub.dto.request.UpdateUserRequest;
import com.incture.commercehub.dto.response.AuthResponse;
import com.incture.commercehub.dto.response.UserResponse;
import java.util.List;

public interface UserService {

    // Register new user
    UserResponse register(RegisterRequest request);

    // Login user
    AuthResponse login(LoginRequest request);

    // Get user by ID
    UserResponse getUserById(Long id);

    // Get all users (Admin)
    List<UserResponse> getAllUsers();

    // Update user
    UserResponse updateUser(Long id, UpdateUserRequest request);

    // Delete user (Admin)
    void deleteUser(Long id);
}