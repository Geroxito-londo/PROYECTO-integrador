package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;

public record EnrolledMemberResponse(
        @JsonProperty("reserva_id")
        Long reservaId,
        @JsonProperty("miembro_id")
        Long miembroId,
        @JsonProperty("miembro")
        String miembro,
        @JsonProperty("documento")
        String documento,
        @JsonProperty("estado")
        ClassReservationStatus estado
) {
}
