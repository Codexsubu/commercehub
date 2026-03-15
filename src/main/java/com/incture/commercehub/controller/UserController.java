package com.incture.commercehub.controller;

import com.incture.commercehub.dto.request.LoginRequest;
import com.incture.commercehub.dto.request.RegisterRequest;
import com.incture.commercehub.dto.request.UpdateUserRequest;
import com.incture.commercehub.dto.response.AuthResponse;
import com.incture.commercehub.dto.response.UserResponse;
import com.incture.commercehub.entity.User;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.exception.UnauthorizedException;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User APIs", description = "User registration, login and management")
public class UserController {

	@Autowired
	private UserService userService;

	@Autowired
	private UserRepository userRepository;

	// Helper: get current logged-in user's ID from JWT 

	private Long getCurrentUserId() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String email = auth.getName();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return user.getId();
	}

	// Helper: check if caller is ADMIN or accessing their own data

	private boolean isAdminOrSelf(Long targetId) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

		return isAdmin || getCurrentUserId().equals(targetId);
	}

	// PUBLIC endpoints 

	// POST /api/users/register — PUBLIC
	@PostMapping("/register")
	public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {

		UserResponse response = userService.register(request);
		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// POST /api/users/login — PUBLIC
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

		AuthResponse response = userService.login(request);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// PROTECTED endpoints 

	// GET /api/users/{id} — SELF or ADMIN only
	@GetMapping("/{id}")
	public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {

		if (!isAdminOrSelf(id)) {
			throw new UnauthorizedException("Access denied: you can only view your own profile");
		}

		UserResponse response = userService.getUserById(id);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// PUT /api/users/{id} — SELF or ADMIN only
	@PutMapping("/{id}")
	public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
			@Valid @RequestBody UpdateUserRequest request) {

		if (!isAdminOrSelf(id)) {
			throw new UnauthorizedException("Access denied: you can only update your own profile");
		}

		UserResponse response = userService.updateUser(id, request);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// GET /api/users — ADMIN only
	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<List<UserResponse>> getAllUsers() {

		List<UserResponse> response = userService.getAllUsers();
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// DELETE /api/users/{id} — ADMIN only
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteUser(@PathVariable Long id) {

		userService.deleteUser(id);
		return new ResponseEntity<>("User deleted successfully", HttpStatus.OK);
	}
}