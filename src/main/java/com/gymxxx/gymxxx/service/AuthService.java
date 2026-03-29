package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.auth.AuthResponse;
import com.gymxxx.gymxxx.dto.auth.LoginRequest;
import com.gymxxx.gymxxx.dto.auth.RefreshTokenRequest;
import com.gymxxx.gymxxx.dto.auth.RefreshTokenResponse;
import com.gymxxx.gymxxx.dto.auth.RegisterRequest;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.UserRepository;
import com.gymxxx.gymxxx.security.CustomUserDetails;
import com.gymxxx.gymxxx.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerMember(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        String documento = request.documento().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "El email ya esta registrado");
        }

        if (userRepository.existsByDocumento(documento)) {
            throw new ApiException(HttpStatus.CONFLICT, "El documento ya esta registrado");
        }

        User user = new User();
        user.setNombre(request.nombre().trim());
        user.setApellido(request.apellido().trim());
        user.setDocumento(documento);
        user.setEmail(normalizedEmail);
        user.setTelefono(request.telefono().trim());
        user.setFechaNacimiento(request.fechaNacimiento());
        user.setContactoEmergencia(request.contactoEmergencia().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRol(Role.MIEMBRO);
        user.setEstadoMembresia(MembershipStatus.PENDIENTE);

        User savedUser = userRepository.save(user);
        return buildAuthResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
            );
        } catch (AuthenticationException exception) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas"));

        return buildAuthResponse(user);
    }

    public RefreshTokenResponse refreshAccessToken(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        String email = jwtService.extractEmail(refreshToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token invalido o expirado"));

        CustomUserDetails userDetails = new CustomUserDetails(user);
        if (!jwtService.isTokenValid(refreshToken, userDetails, "refresh")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token invalido o expirado");
        }

        return new RefreshTokenResponse(jwtService.generateAccessToken(user), "Bearer");
    }

    private AuthResponse buildAuthResponse(User user) {
        return new AuthResponse(
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user),
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getRol(),
                user.tieneMembresiaActiva(),
                user.getEstadoMembresia()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
