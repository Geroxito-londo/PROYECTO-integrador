package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.GroupClassStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record InstructorClassResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("tipo_clase")
        String tipoClase,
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
        @JsonProperty("cantidad_reservas")
        long cantidadReservas,
        @JsonProperty("miembros_inscritos")
        List<EnrolledMemberResponse> miembrosInscritos
) {
}
