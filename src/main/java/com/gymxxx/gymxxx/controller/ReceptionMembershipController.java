package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.membership.AssignMembershipRequest;
import com.gymxxx.gymxxx.dto.membership.MembershipResponse;
import com.gymxxx.gymxxx.dto.membership.RenewMembershipRequest;
import com.gymxxx.gymxxx.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reception/memberships")
@Tag(name = "Membresias Recepcion", description = "Asignacion y renovacion de membresias")
@SecurityRequirement(name = "bearerAuth")
public class ReceptionMembershipController {

    private final MembershipService membershipService;

    public ReceptionMembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PostMapping
    @Operation(summary = "Asignar membresia", description = "Asigna una membresia a un miembro y calcula la fecha fin")
    public ResponseEntity<MembershipResponse> assignMembership(@Valid @RequestBody AssignMembershipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membershipService.assignMembership(request));
    }

    @PostMapping("/renew")
    @Operation(summary = "Renovar membresia", description = "Renueva una membresia proxima a vencer o vencida hace maximo 30 dias")
    public ResponseEntity<MembershipResponse> renewMembership(@Valid @RequestBody RenewMembershipRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membershipService.renewMembership(request));
    }
}
