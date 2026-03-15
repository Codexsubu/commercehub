package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.request.LoginRequest;
import com.incture.commercehub.dto.request.RegisterRequest;
import com.incture.commercehub.dto.request.UpdateUserRequest;
import com.incture.commercehub.dto.response.AuthResponse;
import com.incture.commercehub.dto.response.UserResponse;
import com.incture.commercehub.entity.Role;
import com.incture.commercehub.entity.User;
import com.incture.commercehub.exception.DuplicateResourceException;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.UserService;
import com.incture.commercehub.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private ModelMapper modelMapper; // ← ADDED

	// Register User
	@Override
	public UserResponse register(RegisterRequest request) {
		log.info("Registering new user with email: {}", request.getEmail());

		if (userRepository.existsByEmail(request.getEmail())) {
			log.warn("Registration failed - Email already registered: {}", request.getEmail());
			throw new DuplicateResourceException("Email already registered: " + request.getEmail());
		}

		User user = new User();
		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole(Role.CUSTOMER);

		User savedUser = userRepository.save(user);
		log.info("User registered successfully with id: {}", savedUser.getId());

		return modelMapper.map(savedUser, UserResponse.class);
	}

	// Login
	@Override
	public AuthResponse login(LoginRequest request) {
		log.info("Login attempt for email: {}", request.getEmail());

		authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

		String token = jwtUtil.generateToken(request.getEmail());

		User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
			log.error("User not found during login for email: {}", request.getEmail());
			return new ResourceNotFoundException("User not found");
		});

		log.info("User logged in successfully: {}", request.getEmail());
		return new AuthResponse(token, user.getEmail(), user.getRole().name());
	}

	// Get User By ID
	@Override
	public UserResponse getUserById(Long id) {
		log.info("Fetching user with id: {}", id);

		User user = userRepository.findById(id).orElseThrow(() -> {
			log.error("User not found with id: {}", id);
			return new ResourceNotFoundException("User not found with id: " + id);
		});

		log.info("User fetched successfully with id: {}", id);
		return modelMapper.map(user, UserResponse.class);
	}

	// Get All Users
	@Override
	public List<UserResponse> getAllUsers() {
		log.info("Fetching all users");

		List<UserResponse> users = userRepository.findAll().stream()
				.map(user -> modelMapper.map(user, UserResponse.class)).collect(Collectors.toList());

		log.info("Total users fetched: {}", users.size());
		return users;
	}

	// Update User
	@Override
	public UserResponse updateUser(Long id, UpdateUserRequest request) {
		log.info("Updating user with id: {}", id);

		User user = userRepository.findById(id).orElseThrow(() -> {
			log.error("User not found with id: {}", id);
			return new ResourceNotFoundException("User not found with id: " + id);
		});

		if (request.getName() != null) {
			user.setName(request.getName());
		}

		if (request.getPassword() != null) {
			user.setPassword(passwordEncoder.encode(request.getPassword()));
		}

		User updatedUser = userRepository.save(user);
		log.info("User updated successfully with id: {}", id);
		return modelMapper.map(updatedUser, UserResponse.class);
	}

	// Delete User
	@Override
	public void deleteUser(Long id) {
		log.info("Deleting user with id: {}", id);

		User user = userRepository.findById(id).orElseThrow(() -> {
			log.error("User not found with id: {}", id);
			return new ResourceNotFoundException("User not found with id: " + id);
		});

		userRepository.delete(user);
		log.info("User deleted successfully with id: {}", id);
	}
}