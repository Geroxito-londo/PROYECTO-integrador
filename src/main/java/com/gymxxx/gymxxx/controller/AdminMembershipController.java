package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.membership.CancelMembershipRequest;
import com.gymxxx.gymxxx.dto.membership.MembershipResponse;
import com.gymxxx.gymxxx.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/memberships")
@Tag(name = "Membresias Admin", description = "Cancelacion administrativa de membresias")
@SecurityRequirement(name = "bearerAuth")
public class AdminMembershipController {

    private final MembershipService membershipService;

    public AdminMembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PutMapping("/{membershipId}/cancel")
    @Operation(summary = "Cancelar membresia", description = "Cancela una membresia y registra motivo y fecha de cancelacion")
    public ResponseEntity<MembershipResponse> cancelMembership(
            @PathVariable Long membershipId,
            @Valid @RequestBody CancelMembershipRequest request
    ) {
        return ResponseEntity.ok(membershipService.cancelMembership(membershipId, request));
    }
}
