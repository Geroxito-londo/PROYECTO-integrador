package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.classtype.ClassTypeRequest;
import com.gymxxx.gymxxx.dto.classtype.ClassTypeResponse;
import com.gymxxx.gymxxx.service.ClassTypeService;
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
@RequestMapping("/api/admin/class-types")
@Tag(name = "Tipos de Clase Admin", description = "CRUD de tipos de clases grupales")
@SecurityRequirement(name = "bearerAuth")
public class AdminClassTypeController {

    private final ClassTypeService classTypeService;

    public AdminClassTypeController(ClassTypeService classTypeService) {
        this.classTypeService = classTypeService;
    }

    @PostMapping
    @Operation(summary = "Crear tipo de clase", description = "Crea un nuevo tipo de clase grupal")
    public ResponseEntity<ClassTypeResponse> create(@Valid @RequestBody ClassTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(classTypeService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar tipos de clase", description = "Lista todos los tipos de clase disponibles")
    public ResponseEntity<List<ClassTypeResponse>> listAll() {
        return ResponseEntity.ok(classTypeService.listAll());
    }

    @PutMapping("/{classTypeId}")
    @Operation(summary = "Actualizar tipo de clase", description = "Actualiza un tipo de clase grupal")
    public ResponseEntity<ClassTypeResponse> update(
            @PathVariable Long classTypeId,
            @Valid @RequestBody ClassTypeRequest request
    ) {
        return ResponseEntity.ok(classTypeService.update(classTypeId, request));
    }

    @DeleteMapping("/{classTypeId}")
    @Operation(summary = "Desactivar tipo de clase", description = "Desactiva un tipo de clase grupal")
    public ResponseEntity<ClassTypeResponse> deactivate(@PathVariable Long classTypeId) {
        return ResponseEntity.ok(classTypeService.deactivate(classTypeId));
    }
}
