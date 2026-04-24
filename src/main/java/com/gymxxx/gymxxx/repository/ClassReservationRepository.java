package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.model.ClassReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ClassReservationRepository extends JpaRepository<ClassReservation, Long> {

    long countByClaseGrupalIdAndEstadoIn(Long classId, Collection<ClassReservationStatus> estados);

    Optional<ClassReservation> findByClaseGrupalIdAndMiembroId(Long classId, Long memberId);

    List<ClassReservation> findByMiembroIdAndEstadoIn(Long memberId, Collection<ClassReservationStatus> estados);

    List<ClassReservation> findByClaseGrupalIdOrderByMiembroNombreAscMiembroApellidoAsc(Long classId);

    long countByMiembroIdAndEstadoInAndClaseGrupalFechaBetween(
            Long memberId,
            Collection<ClassReservationStatus> estados,
            LocalDate startDate,
            LocalDate endDate
    );

    long countByClaseGrupalIdInAndEstadoIn(Collection<Long> classIds, Collection<ClassReservationStatus> estados);
}
