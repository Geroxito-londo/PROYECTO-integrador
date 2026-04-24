package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.enums.GroupClassStatus;
import com.gymxxx.gymxxx.model.GroupClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface GroupClassRepository extends JpaRepository<GroupClass, Long> {

    List<GroupClass> findByInstructorIdAndFechaAndEstadoNot(Long instructorId, LocalDate fecha, GroupClassStatus estado);

    List<GroupClass> findBySalaIgnoreCaseAndFechaAndEstadoNot(String sala, LocalDate fecha, GroupClassStatus estado);

    List<GroupClass> findByFechaBetweenAndEstadoOrderByFechaAscHoraInicioAsc(LocalDate startDate, LocalDate endDate, GroupClassStatus estado);

    List<GroupClass> findByInstructorIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(Long instructorId, LocalDate startDate, LocalDate endDate);

    List<GroupClass> findByInstructorIdOrderByFechaAscHoraInicioAsc(Long instructorId);
}
