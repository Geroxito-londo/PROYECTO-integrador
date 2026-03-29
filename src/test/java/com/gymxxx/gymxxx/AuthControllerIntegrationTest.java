package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.auth.LoginRequest;
import com.gymxxx.gymxxx.dto.auth.RefreshTokenRequest;
import com.gymxxx.gymxxx.dto.auth.RegisterRequest;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerShouldCreateMemberWithPendingMembershipAndTokens() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        RegisterRequest request = new RegisterRequest(
                "Ana",
                "Lopez",
                "DOC-" + suffix,
                "ana" + suffix + "@gymxxx.com",
                "3001234567",
                LocalDate.of(1998, 5, 20),
                "Maria Lopez",
                "Password123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("MIEMBRO"))
                .andExpect(jsonPath("$.estado_membresia").value("PENDIENTE"))
                .andExpect(jsonPath("$.membresia_activa").value(false))
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty());
    }

    @Test
    void loginShouldReturnAccessAndRefreshTokens() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String email = "login" + suffix + "@gymxxx.com";
        String rawPassword = "Password123";

        User user = new User();
        user.setNombre("Carlos");
        user.setApellido("Perez");
        user.setDocumento("LOGIN-" + suffix);
        user.setEmail(email);
        user.setTelefono("3010000000");
        user.setFechaNacimiento(LocalDate.of(1995, 1, 10));
        user.setContactoEmergencia("Laura Perez");
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRol(Role.MIEMBRO);
        user.setEstadoMembresia(MembershipStatus.ACTIVA);
        userRepository.save(user);

        LoginRequest request = new LoginRequest(email, rawPassword);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("MIEMBRO"))
                .andExpect(jsonPath("$.membresia_activa").value(true))
                .andExpect(jsonPath("$.access_token").isNotEmpty())
                .andExpect(jsonPath("$.refresh_token").isNotEmpty());
    }

    @Test
    void refreshShouldReturnUnauthorizedForInvalidToken() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest("refresh-token-invalido");

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Token invalido o expirado"));
    }
}
