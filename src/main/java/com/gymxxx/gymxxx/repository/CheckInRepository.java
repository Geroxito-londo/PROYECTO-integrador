package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.model.CheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    Optional<CheckIn> findFirstByMiembroIdAndHoraSalidaIsNullOrderByHoraEntradaDesc(Long miembroId);

    List<CheckIn> findByMiembroIdAndFechaBetweenOrderByFechaDescHoraEntradaDesc(Long miembroId, LocalDate startDate, LocalDate endDate);

    List<CheckIn> findByFechaBetweenOrderByHoraEntradaAsc(LocalDate startDate, LocalDate endDate);

    long countByHoraSalidaIsNull();
}
