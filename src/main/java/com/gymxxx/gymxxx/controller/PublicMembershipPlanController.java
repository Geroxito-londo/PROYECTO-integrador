package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.plan.MembershipPlanResponse;
import com.gymxxx.gymxxx.service.MembershipPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/public/plans")
@Tag(name = "Planes Publicos", description = "Consulta publica de planes de membresia")
public class PublicMembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public PublicMembershipPlanController(MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }

    @GetMapping
    @Operation(summary = "Ver planes disponibles", description = "Lista planes activos ordenados por precio ascendente sin requerir autenticacion")
    public ResponseEntity<List<MembershipPlanResponse>> listAvailablePlans() {
        return ResponseEntity.ok(membershipPlanService.listActivePlans());
    }
}
