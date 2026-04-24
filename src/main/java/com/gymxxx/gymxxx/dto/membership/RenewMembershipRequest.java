package com.gymxxx.gymxxx.dto.membership;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RenewMembershipRequest(
        @NotNull(message = "El miembro es obligatorio")
        @JsonProperty("miembro_id")
        @JsonAlias("miembroId")
        Long miembroId,
        @JsonProperty("plan_id")
        @JsonAlias("planId")
        Long planId,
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
