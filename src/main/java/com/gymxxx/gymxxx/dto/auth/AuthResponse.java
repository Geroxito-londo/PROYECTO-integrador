package com.gymxxx.gymxxx.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticacion")
public record AuthResponse(
        @JsonProperty("access_token")
        String accessToken,
        @JsonProperty("refresh_token")
        String refreshToken,
        @JsonProperty("token_type")
        String tokenType,
        @JsonProperty("user_id")
        Long userId,
        @JsonProperty("email")
        String email,
        @JsonProperty("rol")
        Role rol,
        @JsonProperty("membresia_activa")
        boolean membresiaActiva,
        @JsonProperty("estado_membresia")
        MembershipStatus estadoMembresia
) {
}
