package com.gymxxx.gymxxx.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesion")
public record LoginRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es valido")
        @JsonProperty("email")
        String email,
        @NotBlank(message = "La password es obligatoria")
        @JsonProperty("password")
        String password
) {
}
