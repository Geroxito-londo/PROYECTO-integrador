package com.gymxxx.gymxxx.dto.report;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record PlanIncomeResponse(
        @JsonProperty("plan")
        String plan,
        @JsonProperty("ingresos")
        BigDecimal ingresos
) {
}
