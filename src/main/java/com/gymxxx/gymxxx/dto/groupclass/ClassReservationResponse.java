package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;

import java.time.LocalDateTime;

public record ClassReservationResponse(
        @JsonProperty("id")
        Long id,
        @JsonProperty("clase_grupal_id")
        Long claseGrupalId,
        @JsonProperty("miembro_id")
        Long miembroId,
        @JsonProperty("miembro")
        String miembro,
        @JsonProperty("fecha_reserva")
        LocalDateTime fechaReserva,
        @JsonProperty("estado")
        ClassReservationStatus estado
) {
}
