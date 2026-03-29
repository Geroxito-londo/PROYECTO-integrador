package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.plan.MembershipPlanRequest;
import com.gymxxx.gymxxx.dto.plan.MembershipPlanResponse;
import com.gymxxx.gymxxx.service.MembershipPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/plans")
@Tag(name = "Planes Admin", description = "CRUD de planes de membresia para administradores")
@SecurityRequirement(name = "bearerAuth")
public class AdminMembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public AdminMembershipPlanController(MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }

    @PostMapping
    @Operation(summary = "Crear plan", description = "Crea un nuevo plan de membresia activo")
    public ResponseEntity<MembershipPlanResponse> create(@Valid @RequestBody MembershipPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(membershipPlanService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar planes activos", description = "Lista todos los planes activos ordenados por precio ascendente")
    public ResponseEntity<List<MembershipPlanResponse>> listActive() {
        return ResponseEntity.ok(membershipPlanService.listActivePlans());
    }

    @PutMapping("/{planId}")
    @Operation(summary = "Actualizar plan", description = "Actualiza un plan sin afectar membresias existentes")
    public ResponseEntity<MembershipPlanResponse> update(
            @PathVariable Long planId,
            @Valid @RequestBody MembershipPlanRequest request
    ) {
        return ResponseEntity.ok(membershipPlanService.update(planId, request));
    }

    @DeleteMapping("/{planId}")
    @Operation(summary = "Desactivar plan", description = "Marca un plan como inactivo")
    public ResponseEntity<MembershipPlanResponse> deactivate(@PathVariable Long planId) {
        return ResponseEntity.ok(membershipPlanService.deactivate(planId));
    }
}
