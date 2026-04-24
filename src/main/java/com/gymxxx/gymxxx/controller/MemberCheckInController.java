package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.checkin.AttendanceHistoryResponse;
import com.gymxxx.gymxxx.service.CheckInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/member/check-ins")
@Tag(name = "CheckIn Miembro", description = "Consulta del historial de asistencia del miembro")
@SecurityRequirement(name = "bearerAuth")
public class MemberCheckInController {

    private final CheckInService checkInService;

    public MemberCheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @GetMapping("/history")
    @Operation(summary = "Historial de asistencia", description = "Lista los check-ins del ultimo mes del miembro autenticado")
    public ResponseEntity<AttendanceHistoryResponse> viewMyHistory(Authentication authentication) {
        return ResponseEntity.ok(checkInService.viewMyHistory(authentication.getName()));
    }
}
