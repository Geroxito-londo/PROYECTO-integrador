package com.gymxxx.gymxxx.dto.membership;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.MembershipStatus;

import java.time.LocalDate;

public record MembershipResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("miembro_id")
        Long miembroId,
        @JsonProperty("miembro_nombre")
        String miembroNombre,
        @JsonProperty("plan_id")
        Long planId,
        @JsonProperty("plan_nombre")
        String planNombre,
        @JsonProperty("fecha_inicio")
        LocalDate fechaInicio,
        @JsonProperty("fecha_fin")
        LocalDate fechaFin,
        @JsonProperty("estado")
        MembershipStatus estado,
        @JsonProperty("metodo_pago")
        String metodoPago,
        @JsonProperty("referencia_pago")
        String referenciaPago,
        @JsonProperty("fecha_cancelacion")
        LocalDate fechaCancelacion,
        @JsonProperty("motivo_cancelacion")
        String motivoCancelacion
) {
}
