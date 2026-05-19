package com.auth.jwt.service;

import com.auth.jwt.dto.AuthResponse;
import com.auth.jwt.dto.LoginRequest;
import com.auth.jwt.dto.RegisterRequest;
import com.auth.jwt.entity.Permission;
import com.auth.jwt.entity.RefreshToken;
import com.auth.jwt.entity.Role;
import com.auth.jwt.entity.RoleName;
import com.auth.jwt.entity.User;
import com.auth.jwt.exception.UserAlreadyExistsException;
import com.auth.jwt.repository.RoleRepository;
import com.auth.jwt.repository.UserRepository;
import com.auth.jwt.security.JwtUtil;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private RefreshTokenService refreshTokenService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void shouldRegisterNewUser() {
        RegisterRequest request = new RegisterRequest("test@example.com", "password123", "Test User");

        Role userRole = Role.builder()
                .name(RoleName.ROLE_USER)
                .permissions(Set.of(Permission.USER_READ, Permission.USER_WRITE))
                .build();
        RefreshToken refreshToken = RefreshToken.builder().token("refreshToken").build();

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(roleRepository.findByName(RoleName.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(refreshTokenService.createRefreshToken(any(User.class))).thenReturn(refreshToken);
        when(jwtUtil.generateToken(any(UserDetails.class))).thenReturn("testToken");

        AuthResponse response = authenticationService.register(request);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("testToken", response.getToken());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenRegisteringExistingEmail() {
        RegisterRequest request = new RegisterRequest("existing@example.com", "password", "Name");
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authenticationService.register(request));
    }

    @Test
    void shouldAuthenticateUser() {
        LoginRequest request = new LoginRequest("test@example.com", "password");
        Role userRole = Role.builder()
                .name(RoleName.ROLE_USER)
                .permissions(Set.of(Permission.USER_READ, Permission.USER_WRITE))
                .build();
        User user = User.builder()
                .email("test@example.com")
                .fullName("Test User")
                .roles(Set.of(userRole))
                .build();

        RefreshToken refreshToken = RefreshToken.builder().token("refreshToken").build();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(refreshTokenService.createRefreshToken(user)).thenReturn(refreshToken);
        when(jwtUtil.generateToken(any(UserDetails.class))).thenReturn("testToken");

        AuthResponse response = authenticationService.authenticate(request);

        assertNotNull(response);
        assertEquals("testToken", response.getToken());
        verify(authenticationManager).authenticate(any());
    }
}
