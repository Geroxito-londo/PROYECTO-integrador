package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.GroupClassStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record GroupClassResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("tipo_clase_id")
        Long tipoClaseId,
        @JsonProperty("tipo_clase")
        String tipoClase,
        @JsonProperty("instructor_id")
        Long instructorId,
        @JsonProperty("instructor")
        String instructor,
        @JsonProperty("fecha")
        LocalDate fecha,
        @JsonProperty("hora_inicio")
        LocalTime horaInicio,
        @JsonProperty("hora_fin")
        LocalTime horaFin,
        @JsonProperty("sala")
        String sala,
        @JsonProperty("estado")
        GroupClassStatus estado,
        @JsonProperty("cupos_disponibles")
        int cuposDisponibles
) {
}
