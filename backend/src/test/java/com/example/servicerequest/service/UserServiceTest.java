package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.ChangePasswordRequest;
import com.example.servicerequest.dto.request.UpdateProfileRequest;
import com.example.servicerequest.dto.response.UserProfileResponse;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final String EMAIL = "asha@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    private User user() {
        return User.builder().id(1L).fullName("Asha Rao").email(EMAIL)
                .passwordHash("HASH").phone("9876543210").role(Role.CUSTOMER).active(true).build();
    }

    @Test
    void updateProfileTrimsValues() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response =
                service.updateProfile(EMAIL, new UpdateProfileRequest(" Asha R Rao ", " 9123456789 "));

        assertEquals("Asha R Rao", response.fullName());
        assertEquals("9123456789", response.phone());
        assertEquals(EMAIL, response.email());
    }

    @Test
    void updateProfileStoresBlankPhoneAsNull() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response =
                service.updateProfile(EMAIL, new UpdateProfileRequest("Asha Rao", ""));

        assertNull(response.phone());
    }

    @Test
    void changePasswordStoresNewHash() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(passwordEncoder.matches("password123", "HASH")).thenReturn(true);
        when(passwordEncoder.matches("newpassword123", "HASH")).thenReturn(false);
        when(passwordEncoder.encode("newpassword123")).thenReturn("NEWHASH");

        service.changePassword(EMAIL, new ChangePasswordRequest("password123", "newpassword123"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("NEWHASH", captor.getValue().getPasswordHash());
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(passwordEncoder.matches("wrongpass1", "HASH")).thenReturn(false);

        assertThrows(BadRequestException.class, () ->
                service.changePassword(EMAIL, new ChangePasswordRequest("wrongpass1", "newpassword123")));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePasswordRejectsSamePassword() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(passwordEncoder.matches("password123", "HASH")).thenReturn(true);

        assertThrows(BadRequestException.class, () ->
                service.changePassword(EMAIL, new ChangePasswordRequest("password123", "password123")));

        verify(userRepository, never()).save(any(User.class));
    }
}