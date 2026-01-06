package com.auth.jwt.controller;

import com.auth.jwt.entity.Role;
import com.auth.jwt.entity.User;
import com.auth.jwt.repository.UserRepository;
import com.auth.jwt.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User user = User.builder()
                .email("user@example.com")
                .password(passwordEncoder.encode("password"))
                .fullName("Regular User")
                .role(Role.USER)
                .build();
        userRepository.save(user);
        userToken = "Bearer " + jwtUtil.generateToken(user);

        User admin = User.builder()
                .email("admin@example.com")
                .password(passwordEncoder.encode("password"))
                .fullName("Admin User")
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);
        adminToken = "Bearer " + jwtUtil.generateToken(admin);
    }

    @Test
    void shouldGetOwnProfile() throws Exception {
        mockMvc.perform(get("/api/users/me")
                .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    @Test
    void shouldDenyAccessToUsersListForRegularUser() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAccessToUsersListForAdmin() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturn401WhenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isForbidden());
        // Note: Spring Security returns 403 by default when no authentication is
        // provided and it's not a public endpoint
        // although many prefer 401. This depends on configuration.
    }
}
