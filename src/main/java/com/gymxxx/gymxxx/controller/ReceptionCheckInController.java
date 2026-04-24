package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.checkin.CheckInResponse;
import com.gymxxx.gymxxx.dto.checkin.DocumentLookupRequest;
import com.gymxxx.gymxxx.service.CheckInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reception/check-ins")
@Tag(name = "CheckIn Recepcion", description = "Registro de entradas y salidas del gimnasio")
@SecurityRequirement(name = "bearerAuth")
public class ReceptionCheckInController {

    private final CheckInService checkInService;

    public ReceptionCheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    @PostMapping("/entry")
    @Operation(summary = "Check-in de miembro", description = "Busca al miembro por documento, valida membresia activa y registra la entrada")
    public ResponseEntity<CheckInResponse> registerEntry(@Valid @RequestBody DocumentLookupRequest request) {
        return ResponseEntity.ok(checkInService.registerEntry(request.documento()));
    }

    @PostMapping("/exit")
    @Operation(summary = "Check-out de miembro", description = "Busca al miembro por documento y registra la salida en el check-in activo")
    public ResponseEntity<CheckInResponse> registerExit(@Valid @RequestBody DocumentLookupRequest request) {
        return ResponseEntity.ok(checkInService.registerExit(request.documento()));
    }
}
