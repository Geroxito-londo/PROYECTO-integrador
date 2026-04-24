package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.classtype.ClassTypeRequest;
import com.gymxxx.gymxxx.dto.classtype.ClassTypeResponse;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.repository.ClassTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClassTypeService {

    private final ClassTypeRepository classTypeRepository;

    public ClassTypeService(ClassTypeRepository classTypeRepository) {
        this.classTypeRepository = classTypeRepository;
    }

    @Transactional
    public ClassTypeResponse create(ClassTypeRequest request) {
        ClassType classType = new ClassType();
        applyRequest(classType, request);
        classType.setActivo(true);
        return toResponse(classTypeRepository.save(classType));
    }

    public List<ClassTypeResponse> listAll() {
        return classTypeRepository.findAllByOrderByNombreAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ClassTypeResponse update(Long classTypeId, ClassTypeRequest request) {
        ClassType classType = classTypeRepository.findById(classTypeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tipo de clase no encontrado"));

        applyRequest(classType, request);
        return toResponse(classTypeRepository.save(classType));
    }

    @Transactional
    public ClassTypeResponse deactivate(Long classTypeId) {
        ClassType classType = classTypeRepository.findById(classTypeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tipo de clase no encontrado"));

        classType.setActivo(false);
        return toResponse(classTypeRepository.save(classType));
    }

    private void applyRequest(ClassType classType, ClassTypeRequest request) {
        classType.setNombre(request.nombre().trim());
        classType.setDescripcion(request.descripcion().trim());
        classType.setDuracionMinutos(request.duracionMinutos());
        classType.setCapacidadMaxima(request.capacidadMaxima());
        classType.setRequiereReserva(request.requiereReserva());
    }

    private ClassTypeResponse toResponse(ClassType classType) {
        return new ClassTypeResponse(
                classType.getId(),
                classType.getNombre(),
                classType.getDescripcion(),
                classType.getDuracionMinutos(),
                classType.getCapacidadMaxima(),
                classType.isRequiereReserva(),
                classType.isActivo()
        );
    }
}
