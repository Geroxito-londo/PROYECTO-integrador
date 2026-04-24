package com.gymxxx.gymxxx.dto.membership;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.MembershipStatus;

import java.time.LocalDate;

public record MyMembershipResponse(
        @JsonProperty("estado")
        MembershipStatus estado,
        @JsonProperty("plan_actual")
        String planActual,
        @JsonProperty("fecha_inicio")
        LocalDate fechaInicio,
        @JsonProperty("fecha_fin")
        LocalDate fechaFin,
        @JsonProperty("dias_restantes")
        long diasRestantes,
        @JsonProperty("clases_grupales_disponibles")
        Integer clasesGrupalesDisponibles,
        @JsonProperty("clases_grupales_usadas")
        int clasesGrupalesUsadas
) {
}
