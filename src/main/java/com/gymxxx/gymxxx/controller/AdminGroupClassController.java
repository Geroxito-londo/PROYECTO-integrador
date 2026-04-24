package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.groupclass.GroupClassResponse;
import com.gymxxx.gymxxx.dto.groupclass.ScheduleGroupClassRequest;
import com.gymxxx.gymxxx.service.GroupClassService;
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
@RequestMapping("/api/admin/group-classes")
@Tag(name = "Clases Grupales Admin", description = "Programacion de clases grupales")
@SecurityRequirement(name = "bearerAuth")
public class AdminGroupClassController {

    private final GroupClassService groupClassService;

    public AdminGroupClassController(GroupClassService groupClassService) {
        this.groupClassService = groupClassService;
    }

    @PostMapping
    @Operation(summary = "Programar clase", description = "Programa una clase grupal validando instructor y sala disponibles")
    public ResponseEntity<GroupClassResponse> scheduleClass(@Valid @RequestBody ScheduleGroupClassRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupClassService.scheduleClass(request));
    }
}
