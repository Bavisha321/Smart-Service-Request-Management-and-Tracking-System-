package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.CreateUserRequest;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.UserProfileResponse;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.DuplicateResourceException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminUserService adminUserService;

    @Test
    void createUserHashesPasswordAndKeepsRequestedRole() {
        CreateUserRequest request = new CreateUserRequest(
                " Ravi Kumar ", "Ravi@Example.com", "password123", "", Role.WORKER);

        when(userRepository.existsByEmail("ravi@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("HASHED");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(5L);
            return saved;
        });

        UserProfileResponse response = adminUserService.createUser(request);

        assertEquals(5L, response.id());
        assertEquals("ravi@example.com", response.email());
        assertEquals("Ravi Kumar", response.fullName());
        assertEquals(Role.WORKER, response.role());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("HASHED", captor.getValue().getPasswordHash());
        assertNull(captor.getValue().getPhone());
        assertTrue(captor.getValue().isActive());
    }

    @Test
    void createUserRejectsDuplicateEmail() {
        CreateUserRequest request = new CreateUserRequest(
                "Ravi Kumar", "ravi@example.com", "password123", null, Role.WORKER);
        when(userRepository.existsByEmail("ravi@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> adminUserService.createUser(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void adminCannotDeactivateOwnAccount() {
        User admin = User.builder().id(1L).email("admin@example.com")
                .role(Role.ADMIN).active(true).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(BadRequestException.class,
                () -> adminUserService.updateStatus(1L, false, "Admin@Example.com"));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void adminCanDeactivateAnotherUser() {
        User worker = User.builder().id(2L).email("ravi@example.com")
                .role(Role.WORKER).active(true).build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(worker));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response =
                adminUserService.updateStatus(2L, false, "admin@example.com");

        assertFalse(response.active());
    }

    @Test
    void getUserThrowsWhenNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adminUserService.getUser(99L));
    }

    @Test
    void listUsersCapsPageSizeAndFixesNegativePage() {
        when(userRepository.search(any(), any(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<UserProfileResponse> response =
                adminUserService.listUsers(null, null, null, -5, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(userRepository).search(any(), any(), anyString(), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(50, captor.getValue().getPageSize());
        assertEquals(0, response.content().size());
    }
}