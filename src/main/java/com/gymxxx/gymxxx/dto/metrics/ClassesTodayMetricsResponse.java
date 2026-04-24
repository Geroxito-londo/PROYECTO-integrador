package com.gymxxx.gymxxx.dto.metrics;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ClassesTodayMetricsResponse(
        @JsonProperty("total_clases_hoy")
        long totalClasesHoy,
        @JsonProperty("programadas")
        long programadas,
        @JsonProperty("en_curso")
        long enCurso,
        @JsonProperty("completadas")
        long completadas,
        @JsonProperty("reservas_activas")
        long reservasActivas
) {
}
