package com.gymxxx.gymxxx.repository;

import com.gymxxx.gymxxx.model.ClassType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassTypeRepository extends JpaRepository<ClassType, Long> {

    List<ClassType> findAllByOrderByNombreAsc();

    List<ClassType> findAllByActivoTrueOrderByNombreAsc();

    Optional<ClassType> findByIdAndActivoTrue(Long id);
}
