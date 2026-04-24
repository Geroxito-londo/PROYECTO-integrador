package com.gymxxx.gymxxx.dto.report;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record MembershipReportResponse(
        @JsonProperty("total_membresias_activas")
        long totalMembresiasActivas,
        @JsonProperty("por_vencer_proximos_7_dias")
        long porVencerProximos7Dias,
        @JsonProperty("vencidas_ultimo_mes")
        long vencidasUltimoMes,
        @JsonProperty("ingresos_por_plan")
        List<PlanIncomeResponse> ingresosPorPlan
) {
}
