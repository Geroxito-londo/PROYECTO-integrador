package com.gymxxx.gymxxx.dto.checkin;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceHistoryItemResponse(
        @JsonProperty("fecha")
        LocalDate fecha,
        @JsonProperty("hora_entrada")
        LocalDateTime horaEntrada,
        @JsonProperty("hora_salida")
        LocalDateTime horaSalida,
        @JsonProperty("duracion_minutos")
        Long duracionMinutos
) {
}
