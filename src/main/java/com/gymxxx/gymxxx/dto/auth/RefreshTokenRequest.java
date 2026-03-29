package com.gymxxx.gymxxx.dto.auth;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Refresh token requerido para renovar el access token")
public record RefreshTokenRequest(
        @NotBlank(message = "El refresh token es obligatorio")
        @JsonProperty("refresh_token")
        @JsonAlias("refreshToken")
        String refreshToken
) {
}
