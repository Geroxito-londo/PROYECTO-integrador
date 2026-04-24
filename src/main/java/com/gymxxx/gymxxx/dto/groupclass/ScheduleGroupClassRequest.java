package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleGroupClassRequest(
        @NotNull(message = "El tipo de clase es obligatorio")
        @JsonProperty("tipo_clase_id")
        @JsonAlias("tipoClaseId")
        Long tipoClaseId,
        @NotNull(message = "El instructor es obligatorio")
        @JsonProperty("instructor_id")
        @JsonAlias("instructorId")
        Long instructorId,
        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha debe ser hoy o futura")
        @JsonProperty("fecha")
        LocalDate fecha,
        @NotNull(message = "La hora de inicio es obligatoria")
        @JsonProperty("hora_inicio")
        @JsonAlias("horaInicio")
        LocalTime horaInicio,
        @NotBlank(message = "La sala es obligatoria")
        @JsonProperty("sala")
        String sala
) {
}
