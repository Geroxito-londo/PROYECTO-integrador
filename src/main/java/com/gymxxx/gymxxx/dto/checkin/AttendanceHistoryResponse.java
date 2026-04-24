package com.gymxxx.gymxxx.dto.checkin;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AttendanceHistoryResponse(
        @JsonProperty("total_visitas_mes")
        int totalVisitasMes,
        @JsonProperty("historial")
        List<AttendanceHistoryItemResponse> historial
) {
}
