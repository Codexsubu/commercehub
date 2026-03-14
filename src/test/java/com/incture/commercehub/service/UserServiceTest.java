package com.incture.commercehub.service;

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
import com.incture.commercehub.service.impl.UserServiceImpl;
import com.incture.commercehub.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtUtil jwtUtil;

	@Mock
	private AuthenticationManager authenticationManager;

	@InjectMocks
	private UserServiceImpl userService;

	private User user;
	private RegisterRequest registerRequest;
	private LoginRequest loginRequest;
	private UpdateUserRequest updateUserRequest;

	@BeforeEach
	void setUp() {

		// Setup test user
		user = new User();
		user.setId(1L);
		user.setName("John Doe");
		user.setEmail("john@gmail.com");
		user.setPassword("encoded_password");
		user.setRole(Role.CUSTOMER);

		// Setup register request
		registerRequest = new RegisterRequest();
		registerRequest.setName("John Doe");
		registerRequest.setEmail("john@gmail.com");
		registerRequest.setPassword("123456");

		// Setup login request
		loginRequest = new LoginRequest();
		loginRequest.setEmail("john@gmail.com");
		loginRequest.setPassword("123456");

		// Setup update request
		updateUserRequest = new UpdateUserRequest();
		updateUserRequest.setName("John Updated");
		updateUserRequest.setPassword("newpass123");
	}

	// ✅ Test 1 — Register Success
	@Test
	void testRegister_Success() {

		// Arrange
		when(userRepository.existsByEmail(anyString())).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("encoded_password");
		when(userRepository.save(any(User.class))).thenReturn(user);

		// Act
		UserResponse response = userService.register(registerRequest);

		// Assert
		assertNotNull(response);
		assertEquals("John Doe", response.getName());
		assertEquals("john@gmail.com", response.getEmail());
		assertEquals(Role.CUSTOMER, response.getRole());
		verify(userRepository, times(1)).save(any(User.class));
	}

	// ✅ Test 2 — Register Duplicate Email
	@Test
	void testRegister_DuplicateEmail() {

		// Arrange
		when(userRepository.existsByEmail(anyString())).thenReturn(true);

		// Act & Assert
		assertThrows(DuplicateResourceException.class, () -> userService.register(registerRequest));

		verify(userRepository, never()).save(any(User.class));
	}

	// ✅ Test 3 — Login Success
	@Test
	void testLogin_Success() {

		// Arrange
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
		when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
		when(jwtUtil.generateToken(anyString())).thenReturn("jwt_token");

		// Act
		AuthResponse response = userService.login(loginRequest);

		// Assert
		assertNotNull(response);
		assertEquals("jwt_token", response.getToken());
		assertEquals("john@gmail.com", response.getEmail());
		assertEquals("CUSTOMER", response.getRole());
	}

	// ✅ Test 4 — Get User By ID Success
	@Test
	void testGetUserById_Success() {

		// Arrange
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		// Act
		UserResponse response = userService.getUserById(1L);

		// Assert
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("John Doe", response.getName());
	}

	// ✅ Test 5 — Get User By ID Not Found
	@Test
	void testGetUserById_NotFound() {

		// Arrange
		when(userRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(99L));
	}

	// ✅ Test 6 — Get All Users
	@Test
	void testGetAllUsers_Success() {

		// Arrange
		User user2 = new User();
		user2.setId(2L);
		user2.setName("Jane Doe");
		user2.setEmail("jane@gmail.com");
		user2.setRole(Role.CUSTOMER);

		when(userRepository.findAll()).thenReturn(Arrays.asList(user, user2));

		// Act
		List<UserResponse> responses = userService.getAllUsers();

		// Assert
		assertNotNull(responses);
		assertEquals(2, responses.size());
		assertEquals("John Doe", responses.get(0).getName());
		assertEquals("Jane Doe", responses.get(1).getName());
	}

	// ✅ Test 7 — Update User Success
	@Test
	void testUpdateUser_Success() {

		// Arrange
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(passwordEncoder.encode(anyString())).thenReturn("new_encoded_password");
		when(userRepository.save(any(User.class))).thenReturn(user);

		// Act
		UserResponse response = userService.updateUser(1L, updateUserRequest);

		// Assert
		assertNotNull(response);
		verify(userRepository, times(1)).save(any(User.class));
	}

	// ✅ Test 8 — Delete User Success
	@Test
	void testDeleteUser_Success() {

		// Arrange
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		doNothing().when(userRepository).delete(any(User.class));

		// Act
		userService.deleteUser(1L);

		// Assert
		verify(userRepository, times(1)).delete(any(User.class));
	}

	// ✅ Test 9 — Delete User Not Found
	@Test
	void testDeleteUser_NotFound() {

		// Arrange
		when(userRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(99L));

		verify(userRepository, never()).delete(any(User.class));
	}
}