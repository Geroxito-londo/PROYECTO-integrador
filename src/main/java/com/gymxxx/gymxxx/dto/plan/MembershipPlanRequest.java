package com.gymxxx.gymxxx.dto.plan;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Datos para crear o actualizar un plan de membresia")
public record MembershipPlanRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @JsonProperty("nombre")
        String nombre,
        @NotBlank(message = "La descripcion es obligatoria")
        @JsonProperty("descripcion")
        String descripcion,
        @NotNull(message = "La duracion en dias es obligatoria")
        @Positive(message = "La duracion en dias debe ser mayor a cero")
        @JsonProperty("duracion_dias")
        @JsonAlias("duracionDias")
        Integer duracionDias,
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero")
        @JsonProperty("precio")
        BigDecimal precio,
        @Positive(message = "El maximo de clases grupales debe ser mayor a cero")
        @JsonProperty("max_clases_grupales")
        @JsonAlias("maxClasesGrupales")
        Integer maxClasesGrupales,
        @NotNull(message = "Debe indicar si incluye casillero")
        @JsonProperty("incluye_casillero")
        @JsonAlias("incluyeCasillero")
        Boolean incluyeCasillero
) {
}
