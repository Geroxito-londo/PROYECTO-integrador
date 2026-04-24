package com.gymxxx.gymxxx.dto.instructor;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;
import java.util.List;

public record InstructorRequest(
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
        @NotEmpty(message = "Debe indicar al menos una especialidad")
        @JsonProperty("especialidades")
        List<Long> especialidades
) {
}
