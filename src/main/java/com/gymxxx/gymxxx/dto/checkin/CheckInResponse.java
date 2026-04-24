package com.gymxxx.gymxxx.dto.checkin;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.gymxxx.gymxxx.enums.MembershipStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CheckInResponse(
        @JsonProperty("registro_realizado")
        boolean registroRealizado,
        @JsonProperty("alerta")
        String alerta,
        @JsonProperty("check_in_id")
        Long checkInId,
        @JsonProperty("miembro_id")
        Long miembroId,
        @JsonProperty("miembro")
        String miembro,
        @JsonProperty("documento")
        String documento,
        @JsonProperty("plan_actual")
        String planActual,
        @JsonProperty("estado_membresia")
        MembershipStatus estadoMembresia,
        @JsonProperty("fecha")
        LocalDate fecha,
        @JsonProperty("hora_entrada")
        LocalDateTime horaEntrada,
        @JsonProperty("hora_salida")
        LocalDateTime horaSalida,
        @JsonProperty("duracion_minutos")
        Long duracionMinutos
) {
}
