package com.auth.jwt.service;

import com.auth.jwt.dto.AuthResponse;
import com.auth.jwt.dto.LoginRequest;
import com.auth.jwt.dto.RegisterRequest;
import com.auth.jwt.dto.RefreshTokenRequest;
import com.auth.jwt.dto.RegistrationResponse;
import com.auth.jwt.dto.TokenRefreshResponse;
import com.auth.jwt.entity.Permission;
import com.auth.jwt.entity.RefreshToken;
import com.auth.jwt.entity.Role;
import com.auth.jwt.entity.RoleName;
import com.auth.jwt.entity.User;
import com.auth.jwt.exception.InvalidCredentialsException;
import com.auth.jwt.exception.UserAlreadyExistsException;
import com.auth.jwt.repository.RoleRepository;
import com.auth.jwt.repository.UserRepository;
import com.auth.jwt.security.JwtUtil;
import com.auth.jwt.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for handling authentication operations.
 * Provides registration, login, refresh, and logout flows.
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.admin.registration-code:admin-secret-code}")
    private String adminRegistrationCode;

    public RegistrationResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        // Determine role based on adminCode
        RoleName roleName = RoleName.ROLE_USER;
        if (request.getAdminCode() != null && !request.getAdminCode().isEmpty()
                && request.getAdminCode().equals(adminRegistrationCode)) {
            roleName = RoleName.ROLE_ADMIN;
        }

        Role role = getOrCreateRole(roleName);
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .roles(Set.of(role))
                .build();

        User savedUser = userRepository.save(user);
        return buildRegistrationResponse(savedUser);
    }

    public AuthResponse authenticate(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        user.setLastLoginAt(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        UserPrincipal principal = UserPrincipal.fromUser(user);
        String accessToken = jwtUtil.generateToken(principal);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }

    public TokenRefreshResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
        User user = refreshToken.getUser();
        UserPrincipal principal = UserPrincipal.fromUser(user);
        String accessToken = jwtUtil.generateToken(principal);
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user);

        return TokenRefreshResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken.getToken())
                .expiresIn(jwtUtil.getJwtExpiration())
                .tokenType("Bearer")
                .build();
    }

    public void logout(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
        refreshTokenService.revokeToken(refreshToken);
    }

    private Role getOrCreateRole(RoleName name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(name)
                        .permissions(defaultPermissions(name))
                        .build()));
    }

    private Set<Permission> defaultPermissions(RoleName roleName) {
        if (RoleName.ROLE_ADMIN.equals(roleName)) {
            return Set.of(Permission.USER_READ, Permission.USER_WRITE, Permission.USER_DELETE, Permission.USER_MANAGE, Permission.ROLE_MANAGE);
        }
        return Set.of(Permission.USER_READ, Permission.USER_WRITE);
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(roles)
                .expiresIn(jwtUtil.getJwtExpiration())
                .build();
    }

    private RegistrationResponse buildRegistrationResponse(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());

        return RegistrationResponse.builder()
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(roles)
                .message("Registration successful")
                .build();
    }
}
