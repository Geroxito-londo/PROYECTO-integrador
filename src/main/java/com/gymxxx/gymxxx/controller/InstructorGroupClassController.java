package com.gymxxx.gymxxx.controller;

import com.gymxxx.gymxxx.dto.groupclass.AttendanceRequest;
import com.gymxxx.gymxxx.dto.groupclass.InstructorClassResponse;
import com.gymxxx.gymxxx.service.InstructorClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/instructor/group-classes")
@Tag(name = "Clases Grupales Instructor", description = "Consulta de clases y registro de asistencia del instructor")
@SecurityRequirement(name = "bearerAuth")
public class InstructorGroupClassController {

    private final InstructorClassService instructorClassService;

    public InstructorGroupClassController(InstructorClassService instructorClassService) {
        this.instructorClassService = instructorClassService;
    }

    @GetMapping("/me")
    @Operation(summary = "Ver mis clases", description = "Lista clases futuras y de la ultima semana del instructor autenticado")
    public ResponseEntity<List<InstructorClassResponse>> viewMyClasses(Authentication authentication) {
        return ResponseEntity.ok(instructorClassService.viewMyClasses(authentication.getName()));
    }

    @PutMapping("/{classId}/attendance")
    @Operation(summary = "Registrar asistencia", description = "Permite al instructor asignado marcar ASISTIO o NO_ASISTIO")
    public ResponseEntity<InstructorClassResponse> registerAttendance(
            @PathVariable Long classId,
            @Valid @RequestBody AttendanceRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(instructorClassService.registerAttendance(classId, request, authentication.getName()));
    }
}
