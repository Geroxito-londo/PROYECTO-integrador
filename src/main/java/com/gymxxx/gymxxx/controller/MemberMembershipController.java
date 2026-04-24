package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.membership.MyMembershipResponse;
import com.gymxxx.gymxxx.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/member/membership")
@Tag(name = "Membresias Miembro", description = "Consulta de membresia actual del miembro autenticado")
@SecurityRequirement(name = "bearerAuth")
public class MemberMembershipController {

    private final MembershipService membershipService;

    public MemberMembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @GetMapping("/me")
    @Operation(summary = "Ver mi membresia", description = "Muestra el estado actual de la membresia del miembro autenticado")
    public ResponseEntity<MyMembershipResponse> viewMyMembership(Authentication authentication) {
        return ResponseEntity.ok(membershipService.viewMyMembership(authentication.getName()));
    }
}
