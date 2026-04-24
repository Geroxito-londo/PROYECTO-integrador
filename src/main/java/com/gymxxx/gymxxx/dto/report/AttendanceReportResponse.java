package com.gymxxx.gymxxx.dto.report;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceReportResponse(
        @JsonProperty("total_check_ins")
        long totalCheckIns,
        @JsonProperty("promedio_diario")
        double promedioDiario,
        @JsonProperty("hora_pico")
        LocalTime horaPico,
        @JsonProperty("dia_mas_concurrido")
        LocalDate diaMasConcurrido
) {
}
