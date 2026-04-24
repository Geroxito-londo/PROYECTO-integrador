package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.report.AttendanceReportResponse;
import com.gymxxx.gymxxx.dto.report.MembershipReportResponse;
import com.gymxxx.gymxxx.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/reports")
@Tag(name = "Reportes Admin", description = "Reportes de asistencia y membresias")
@SecurityRequirement(name = "bearerAuth")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/attendance")
    @Operation(summary = "Reporte de asistencia", description = "Retorna total de check-ins, promedio diario, hora pico y dia mas concurrido")
    public ResponseEntity<AttendanceReportResponse> attendanceReport(
            @RequestParam("fecha_inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("fecha_fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(reportService.buildAttendanceReport(startDate, endDate));
    }

    @GetMapping("/memberships")
    @Operation(summary = "Reporte de membresias", description = "Retorna estado actual de membresias e ingresos por plan")
    public ResponseEntity<MembershipReportResponse> membershipReport(
            @RequestParam("fecha_inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("fecha_fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(reportService.buildMembershipReport(startDate, endDate));
    }
}
