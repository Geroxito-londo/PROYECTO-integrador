package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.instructor.InstructorRequest;
import com.gymxxx.gymxxx.dto.instructor.InstructorResponse;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.ClassTypeRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class InstructorService {

    private static final String DEFAULT_INSTRUCTOR_PASSWORD = "Instructor123*";

    private final UserRepository userRepository;
    private final ClassTypeRepository classTypeRepository;
    private final PasswordEncoder passwordEncoder;

    public InstructorService(
            UserRepository userRepository,
            ClassTypeRepository classTypeRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.classTypeRepository = classTypeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public InstructorResponse create(InstructorRequest request) {
        validateUniqueUserData(request.email(), request.documento(), null);

        User instructor = new User();
        applyRequest(instructor, request);
        instructor.setPassword(passwordEncoder.encode(DEFAULT_INSTRUCTOR_PASSWORD));
        instructor.setRol(Role.INSTRUCTOR);
        instructor.setActivo(true);

        User savedInstructor = userRepository.save(instructor);
        return toResponse(savedInstructor, DEFAULT_INSTRUCTOR_PASSWORD);
    }

    @Transactional(readOnly = true)
    public List<InstructorResponse> list(Long specialtyId) {
        return userRepository.findAllByRolOrderByNombreAscApellidoAsc(Role.INSTRUCTOR)
                .stream()
                .filter(instructor -> specialtyId == null || instructor.getEspecialidades().stream().anyMatch(type -> type.getId().equals(specialtyId)))
                .map(instructor -> toResponse(instructor, null))
                .toList();
    }

    @Transactional
    public InstructorResponse update(Long instructorId, InstructorRequest request) {
        User instructor = findInstructor(instructorId);
        validateUniqueUserData(request.email(), request.documento(), instructorId);
        applyRequest(instructor, request);
        return toResponse(userRepository.save(instructor), null);
    }

    @Transactional
    public InstructorResponse deactivate(Long instructorId) {
        User instructor = findInstructor(instructorId);
        instructor.setActivo(false);
        return toResponse(userRepository.save(instructor), null);
    }

    private void applyRequest(User instructor, InstructorRequest request) {
        instructor.setNombre(request.nombre().trim());
        instructor.setApellido(request.apellido().trim());
        instructor.setDocumento(request.documento().trim());
        instructor.setEmail(request.email().trim().toLowerCase());
        instructor.setTelefono(request.telefono().trim());
        instructor.setFechaNacimiento(request.fechaNacimiento());
        instructor.setContactoEmergencia(request.contactoEmergencia().trim());
        instructor.setEspecialidades(resolveSpecialties(request.especialidades()));
    }

    private Set<ClassType> resolveSpecialties(List<Long> specialtyIds) {
        Set<ClassType> specialties = new LinkedHashSet<>(classTypeRepository.findAllById(specialtyIds));
        if (specialties.size() != specialtyIds.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Una o mas especialidades no existen");
        }
        return specialties;
    }

    private void validateUniqueUserData(String email, String document, Long currentInstructorId) {
        String normalizedEmail = email.trim().toLowerCase();
        String normalizedDocument = document.trim();

        userRepository.findAll().stream()
                .filter(user -> currentInstructorId == null || !user.getId().equals(currentInstructorId))
                .filter(user -> user.getEmail().equalsIgnoreCase(normalizedEmail))
                .findFirst()
                .ifPresent(user -> {
                    throw new ApiException(HttpStatus.CONFLICT, "El email ya esta registrado");
                });

        userRepository.findAll().stream()
                .filter(user -> currentInstructorId == null || !user.getId().equals(currentInstructorId))
                .filter(user -> user.getDocumento().equalsIgnoreCase(normalizedDocument))
                .findFirst()
                .ifPresent(user -> {
                    throw new ApiException(HttpStatus.CONFLICT, "El documento ya esta registrado");
                });
    }

    private User findInstructor(Long instructorId) {
        return userRepository.findByIdAndRol(instructorId, Role.INSTRUCTOR)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Instructor no encontrado"));
    }

    private InstructorResponse toResponse(User instructor, String temporaryPassword) {
        return new InstructorResponse(
                instructor.getId(),
                instructor.getNombre(),
                instructor.getApellido(),
                instructor.getDocumento(),
                instructor.getEmail(),
                instructor.getTelefono(),
                instructor.isActivo(),
                instructor.getEspecialidades().stream().map(ClassType::getNombre).sorted().toList(),
                temporaryPassword
        );
    }
}
