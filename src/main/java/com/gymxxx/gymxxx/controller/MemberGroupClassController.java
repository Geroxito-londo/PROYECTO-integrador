package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.groupclass.ClassReservationResponse;
import com.gymxxx.gymxxx.dto.groupclass.GroupClassResponse;
import com.gymxxx.gymxxx.service.GroupClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/member/group-classes")
@Tag(name = "Clases Grupales Miembro", description = "Consulta y reservas de clases grupales")
@SecurityRequirement(name = "bearerAuth")
public class MemberGroupClassController {

    private final GroupClassService groupClassService;

    public MemberGroupClassController(GroupClassService groupClassService) {
        this.groupClassService = groupClassService;
    }

    @GetMapping("/available")
    @Operation(summary = "Ver clases disponibles", description = "Lista clases programadas de los proximos 7 dias con filtros opcionales")
    public ResponseEntity<List<GroupClassResponse>> listAvailableClasses(
            Authentication authentication,
            @RequestParam(required = false, name = "tipo_clase_id") Long classTypeId,
            @RequestParam(required = false, name = "instructor_id") Long instructorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return ResponseEntity.ok(groupClassService.listAvailableClasses(authentication.getName(), classTypeId, instructorId, fecha));
    }

    @PostMapping("/{classId}/reservations")
    @Operation(summary = "Reservar clase", description = "Reserva un cupo para el miembro autenticado si cumple las validaciones")
    public ResponseEntity<ClassReservationResponse> reserveClass(@PathVariable Long classId, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupClassService.reserveClass(classId, authentication.getName()));
    }

    @PutMapping("/{classId}/reservations/cancel")
    @Operation(summary = "Cancelar reserva", description = "Cancela la reserva del miembro autenticado si faltan mas de 2 horas")
    public ResponseEntity<ClassReservationResponse> cancelReservation(@PathVariable Long classId, Authentication authentication) {
        return ResponseEntity.ok(groupClassService.cancelReservation(classId, authentication.getName()));
    }
}
