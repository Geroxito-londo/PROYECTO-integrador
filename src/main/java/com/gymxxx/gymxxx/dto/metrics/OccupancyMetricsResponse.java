package com.gymxxx.gymxxx.dto.metrics;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OccupancyMetricsResponse(
        @JsonProperty("miembros_actualmente_en_gimnasio")
        long miembrosActualmenteEnGimnasio
) {
}
