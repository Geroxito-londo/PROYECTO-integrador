package com.gymxxx.gymxxx.dto.auth;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Datos requeridos para registrar un miembro")
public record RegisterRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @JsonProperty("nombre")
        String nombre,
        @NotBlank(message = "El apellido es obligatorio")
        @JsonProperty("apellido")
        String apellido,
        @NotBlank(message = "El documento es obligatorio")
        @JsonProperty("documento")
        String documento,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es valido")
        @JsonProperty("email")
        String email,
        @NotBlank(message = "El telefono es obligatorio")
        @JsonProperty("telefono")
        String telefono,
        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        @JsonProperty("fecha_nacimiento")
        @JsonAlias("fechaNacimiento")
        LocalDate fechaNacimiento,
        @NotBlank(message = "El contacto de emergencia es obligatorio")
        @JsonProperty("contacto_emergencia")
        @JsonAlias("contactoEmergencia")
        String contactoEmergencia,
        @NotBlank(message = "La password es obligatoria")
        @Size(min = 8, message = "La password debe tener al menos 8 caracteres")
        @JsonProperty("password")
        String password
) {
}
