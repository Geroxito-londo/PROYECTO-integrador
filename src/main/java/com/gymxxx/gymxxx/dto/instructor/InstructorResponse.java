package com.gymxxx.gymxxx.dto.instructor;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record InstructorResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("nombre")
        String nombre,
        @JsonProperty("apellido")
        String apellido,
        @JsonProperty("documento")
        String documento,
        @JsonProperty("email")
        String email,
        @JsonProperty("telefono")
        String telefono,
        @JsonProperty("activo")
        boolean activo,
        @JsonProperty("especialidades")
        List<String> especialidades,
        @JsonProperty("password_temporal")
        String passwordTemporal
) {
}
