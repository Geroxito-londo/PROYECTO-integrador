package com.gymxxx.gymxxx.dto.plan;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record MembershipPlanResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("nombre")
        String nombre,
        @JsonProperty("descripcion")
        String descripcion,
        @JsonProperty("duracion_dias")
        Integer duracionDias,
        @JsonProperty("precio")
        BigDecimal precio,
        @JsonProperty("max_clases_grupales")
        Integer maxClasesGrupales,
        @JsonProperty("incluye_casillero")
        boolean incluyeCasillero,
        @JsonProperty("activo")
        boolean activo
) {
}
