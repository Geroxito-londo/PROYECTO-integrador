package com.gymxxx.gymxxx.dto.membership;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AssignMembershipRequest(
        @NotNull(message = "El miembro es obligatorio")
        @JsonProperty("miembro_id")
        @JsonAlias("miembroId")
        Long miembroId,
        @NotNull(message = "El plan es obligatorio")
        @JsonProperty("plan_id")
        @JsonAlias("planId")
        Long planId,
        @NotNull(message = "La fecha de inicio es obligatoria")
        @FutureOrPresent(message = "La fecha de inicio debe ser hoy o futura")
        @JsonProperty("fecha_inicio")
        @JsonAlias("fechaInicio")
        LocalDate fechaInicio,
        @NotBlank(message = "El metodo de pago es obligatorio")
        @JsonProperty("metodo_pago")
        @JsonAlias("metodoPago")
        String metodoPago,
        @NotBlank(message = "La referencia de pago es obligatoria")
        @JsonProperty("referencia_pago")
        @JsonAlias("referenciaPago")
        String referenciaPago
) {
}
