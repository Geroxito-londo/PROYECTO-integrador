package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.metrics.ClassesTodayMetricsResponse;
import com.gymxxx.gymxxx.dto.metrics.OccupancyMetricsResponse;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.enums.GroupClassStatus;
import com.gymxxx.gymxxx.repository.CheckInRepository;
import com.gymxxx.gymxxx.repository.ClassReservationRepository;
import com.gymxxx.gymxxx.repository.GroupClassRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumSet;

@Service
public class MetricsService {

    private final CheckInRepository checkInRepository;
    private final GroupClassRepository groupClassRepository;
    private final ClassReservationRepository classReservationRepository;

    public MetricsService(
            CheckInRepository checkInRepository,
            GroupClassRepository groupClassRepository,
            ClassReservationRepository classReservationRepository
    ) {
        this.checkInRepository = checkInRepository;
        this.groupClassRepository = groupClassRepository;
        this.classReservationRepository = classReservationRepository;
    }

    public OccupancyMetricsResponse getOccupancy() {
        return new OccupancyMetricsResponse(checkInRepository.countByHoraSalidaIsNull());
    }

    public ClassesTodayMetricsResponse getTodayClasses() {
        LocalDate today = LocalDate.now();
        var classesToday = groupClassRepository.findAll().stream()
                .filter(groupClass -> groupClass.getFecha().equals(today))
                .toList();

        long activeReservations = classesToday.isEmpty()
                ? 0
                : classReservationRepository.countByClaseGrupalIdInAndEstadoIn(
                        classesToday.stream().map(groupClass -> groupClass.getId()).toList(),
                        EnumSet.of(ClassReservationStatus.RESERVADA, ClassReservationStatus.ASISTIO, ClassReservationStatus.NO_ASISTIO)
                );

        return new ClassesTodayMetricsResponse(
                classesToday.size(),
                classesToday.stream().filter(groupClass -> groupClass.getEstado() == GroupClassStatus.PROGRAMADA).count(),
                classesToday.stream().filter(groupClass -> groupClass.getEstado() == GroupClassStatus.EN_CURSO).count(),
                classesToday.stream().filter(groupClass -> groupClass.getEstado() == GroupClassStatus.COMPLETADA).count(),
                activeReservations
        );
    }
}
