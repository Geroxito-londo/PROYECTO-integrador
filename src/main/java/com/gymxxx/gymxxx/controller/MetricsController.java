package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.metrics.ClassesTodayMetricsResponse;
import com.gymxxx.gymxxx.dto.metrics.OccupancyMetricsResponse;
import com.gymxxx.gymxxx.service.MetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/metrics")
@Tag(name = "Metrics Service", description = "Servicio de metricas de ocupacion y clases del dia")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/occupancy")
    @Operation(summary = "Ocupacion actual", description = "Retorna la cantidad de miembros actualmente en el gimnasio")
    public ResponseEntity<OccupancyMetricsResponse> getOccupancy() {
        return ResponseEntity.ok(metricsService.getOccupancy());
    }

    @GetMapping("/classes/today")
    @Operation(summary = "Resumen de clases del dia", description = "Retorna el resumen de clases grupales programadas hoy")
    public ResponseEntity<ClassesTodayMetricsResponse> getTodayClasses() {
        return ResponseEntity.ok(metricsService.getTodayClasses());
    }
}
