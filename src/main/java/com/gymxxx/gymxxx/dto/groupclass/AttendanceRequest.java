package com.gymxxx.gymxxx.dto.groupclass;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AttendanceRequest(
        @NotEmpty(message = "Debe enviar al menos una asistencia")
        @Valid
        @JsonProperty("asistencias")
        List<AttendanceItemRequest> asistencias
) {
}
