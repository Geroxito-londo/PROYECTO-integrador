package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import jakarta.validation.constraints.NotNull;

public record AttendanceItemRequest(
        @NotNull(message = "La reserva es obligatoria")
        @JsonProperty("reserva_id")
        @JsonAlias("reservaId")
        Long reservaId,
        @NotNull(message = "El estado es obligatorio")
        @JsonProperty("estado")
        ClassReservationStatus estado
) {
}
