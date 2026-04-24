package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.instructor.InstructorRequest;
import com.gymxxx.gymxxx.dto.instructor.InstructorResponse;
import com.gymxxx.gymxxx.service.InstructorService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/instructors")
@Tag(name = "Instructores Admin", description = "CRUD de instructores del gimnasio")
@SecurityRequirement(name = "bearerAuth")
public class AdminInstructorController {

    private final InstructorService instructorService;

    public AdminInstructorController(InstructorService instructorService) {
        this.instructorService = instructorService;
    }

    @PostMapping
    @Operation(summary = "Crear instructor", description = "Crea un usuario con rol INSTRUCTOR y registra sus especialidades")
    public ResponseEntity<InstructorResponse> create(@Valid @RequestBody InstructorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(instructorService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar instructores", description = "Lista instructores y permite filtrar por especialidad")
    public ResponseEntity<List<InstructorResponse>> list(
            @RequestParam(required = false, name = "especialidad_id") Long specialtyId
    ) {
        return ResponseEntity.ok(instructorService.list(specialtyId));
    }

    @PutMapping("/{instructorId}")
    @Operation(summary = "Actualizar instructor", description = "Actualiza los datos y especialidades de un instructor")
    public ResponseEntity<InstructorResponse> update(
            @PathVariable Long instructorId,
            @Valid @RequestBody InstructorRequest request
    ) {
        return ResponseEntity.ok(instructorService.update(instructorId, request));
    }

    @DeleteMapping("/{instructorId}")
    @Operation(summary = "Desactivar instructor", description = "Marca al instructor como inactivo")
    public ResponseEntity<InstructorResponse> deactivate(@PathVariable Long instructorId) {
        return ResponseEntity.ok(instructorService.deactivate(instructorId));
    }
}
