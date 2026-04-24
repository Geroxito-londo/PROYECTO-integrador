package com.gymxxx.gymxxx.dto.classtype;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ClassTypeResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("nombre")
        String nombre,
        @JsonProperty("descripcion")
        String descripcion,
        @JsonProperty("duracion_minutos")
        Integer duracionMinutos,
        @JsonProperty("capacidad_maxima")
        Integer capacidadMaxima,
        @JsonProperty("requiere_reserva")
        boolean requiereReserva,
        @JsonProperty("activo")
        boolean activo
) {
}
