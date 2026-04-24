package com.gymxxx.gymxxx.dto.classtype;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ClassTypeRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @JsonProperty("nombre")
        String nombre,
        @NotBlank(message = "La descripcion es obligatoria")
        @JsonProperty("descripcion")
        String descripcion,
        @NotNull(message = "La duracion es obligatoria")
        @Positive(message = "La duracion debe ser mayor a cero")
        @JsonProperty("duracion_minutos")
        @JsonAlias("duracionMinutos")
        Integer duracionMinutos,
        @NotNull(message = "La capacidad maxima es obligatoria")
        @Positive(message = "La capacidad maxima debe ser mayor a cero")
        @JsonProperty("capacidad_maxima")
        @JsonAlias("capacidadMaxima")
        Integer capacidadMaxima,
        @NotNull(message = "Debe indicar si requiere reserva")
        @JsonProperty("requiere_reserva")
        @JsonAlias("requiereReserva")
        Boolean requiereReserva
) {
}
