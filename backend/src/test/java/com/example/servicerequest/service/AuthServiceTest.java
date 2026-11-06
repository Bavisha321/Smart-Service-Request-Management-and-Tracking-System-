package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.LoginRequest;
import com.example.servicerequest.dto.request.RegisterRequest;
import com.example.servicerequest.dto.response.AuthResponse;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.exception.DuplicateResourceException;
import com.example.servicerequest.repository.UserRepository;
import com.example.servicerequest.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesCustomerWithHashedPassword() {
        RegisterRequest request = new RegisterRequest("  Asha Rao ", "Asha@Example.com", "password123", "");

        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("HASHED");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(jwtUtil.generateToken("asha@example.com", "CUSTOMER")).thenReturn("fake-token");

        AuthResponse response = authService.register(request);

        assertEquals("fake-token", response.getToken());
        assertEquals("asha@example.com", response.getEmail());
        assertEquals("Asha Rao", response.getFullName());
        assertEquals(Role.CUSTOMER, response.getRole());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("HASHED", captor.getValue().getPasswordHash());
        assertNull(captor.getValue().getPhone());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("Asha Rao", "asha@example.com", "password123", null);
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginSucceedsWithCorrectPassword() {
        User user = User.builder()
                .id(2L)
                .fullName("Ravi Kumar")
                .email("ravi@example.com")
                .passwordHash("HASHED")
                .role(Role.WORKER)
                .active(true)
                .build();

        when(userRepository.findByEmail("ravi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "HASHED")).thenReturn(true);
        when(jwtUtil.generateToken("ravi@example.com", "WORKER")).thenReturn("worker-token");

        AuthResponse response = authService.login(new LoginRequest("ravi@example.com", "password123"));

        assertEquals("worker-token", response.getToken());
        assertEquals(Role.WORKER, response.getRole());
    }

    @Test
    void loginFailsWithWrongPassword() {
        User user = User.builder()
                .id(2L)
                .email("ravi@example.com")
                .passwordHash("HASHED")
                .role(Role.WORKER)
                .active(true)
                .build();

        when(userRepository.findByEmail("ravi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-pass", "HASHED")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("ravi@example.com", "wrong-pass")));

        verify(jwtUtil, never()).generateToken(anyString(), anyString());
    }

    @Test
    void loginFailsForUnknownEmail() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("nobody@example.com", "password123")));
    }

    @Test
    void loginFailsForDeactivatedUser() {
        User user = User.builder()
                .id(3L)
                .email("old@example.com")
                .passwordHash("HASHED")
                .role(Role.CUSTOMER)
                .active(false)
                .build();

        when(userRepository.findByEmail("old@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "HASHED")).thenReturn(true);

        assertThrows(DisabledException.class,
                () -> authService.login(new LoginRequest("old@example.com", "password123")));
    }
}