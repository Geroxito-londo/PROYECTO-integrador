package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.groupclass.ClassReservationResponse;
import com.gymxxx.gymxxx.dto.groupclass.GroupClassResponse;
import com.gymxxx.gymxxx.dto.groupclass.ScheduleGroupClassRequest;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.enums.GroupClassStatus;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.ClassReservation;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.model.GroupClass;
import com.gymxxx.gymxxx.model.Membership;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.ClassReservationRepository;
import com.gymxxx.gymxxx.repository.ClassTypeRepository;
import com.gymxxx.gymxxx.repository.GroupClassRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

@Service
public class GroupClassService {

    private static final EnumSet<ClassReservationStatus> ACTIVE_RESERVATION_STATUSES =
            EnumSet.of(ClassReservationStatus.RESERVADA, ClassReservationStatus.ASISTIO, ClassReservationStatus.NO_ASISTIO);

    private final GroupClassRepository groupClassRepository;
    private final ClassTypeRepository classTypeRepository;
    private final UserRepository userRepository;
    private final ClassReservationRepository classReservationRepository;
    private final MembershipService membershipService;

    public GroupClassService(
            GroupClassRepository groupClassRepository,
            ClassTypeRepository classTypeRepository,
            UserRepository userRepository,
            ClassReservationRepository classReservationRepository,
            MembershipService membershipService
    ) {
        this.groupClassRepository = groupClassRepository;
        this.classTypeRepository = classTypeRepository;
        this.userRepository = userRepository;
        this.classReservationRepository = classReservationRepository;
        this.membershipService = membershipService;
    }

    @Transactional
    public GroupClassResponse scheduleClass(ScheduleGroupClassRequest request) {
        ClassType classType = classTypeRepository.findByIdAndActivoTrue(request.tipoClaseId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tipo de clase activo no encontrado"));

        User instructor = userRepository.findByIdAndRol(request.instructorId(), Role.INSTRUCTOR)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Instructor no encontrado"));

        if (!instructor.isActivo()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El instructor se encuentra inactivo");
        }

        if (instructor.getEspecialidades().stream().noneMatch(specialty -> specialty.getId().equals(request.tipoClaseId()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El instructor no tiene la especialidad para dictar ese tipo de clase");
        }

        validateInstructorAvailability(instructor.getId(), request.fecha(), request.horaInicio(), classType.getDuracionMinutos());
        validateRoomAvailability(request.sala().trim(), request.fecha(), request.horaInicio(), classType.getDuracionMinutos());

        GroupClass groupClass = new GroupClass();
        groupClass.setTipoClase(classType);
        groupClass.setInstructor(instructor);
        groupClass.setFecha(request.fecha());
        groupClass.setHoraInicio(request.horaInicio());
        groupClass.setSala(request.sala().trim());
        groupClass.setEstado(GroupClassStatus.PROGRAMADA);

        return toResponse(groupClassRepository.save(groupClass));
    }

    @Transactional(readOnly = true)
    public List<GroupClassResponse> listAvailableClasses(String email, Long classTypeId, Long instructorId, LocalDate fecha) {
        User member = membershipService.findMemberByEmail(email);
        membershipService.requireMembershipForDate(member.getId(), LocalDate.now());

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        return groupClassRepository.findByFechaBetweenAndEstadoOrderByFechaAscHoraInicioAsc(today, today.plusDays(7), GroupClassStatus.PROGRAMADA)
                .stream()
                .filter(groupClass -> classTypeId == null || groupClass.getTipoClase().getId().equals(classTypeId))
                .filter(groupClass -> instructorId == null || groupClass.getInstructor().getId().equals(instructorId))
                .filter(groupClass -> fecha == null || groupClass.getFecha().equals(fecha))
                .filter(groupClass -> !groupClass.getFecha().equals(today) || groupClass.getHoraInicio().isAfter(now))
                .map(this::toResponse)
                .filter(response -> response.cuposDisponibles() > 0)
                .toList();
    }

    @Transactional
    public ClassReservationResponse reserveClass(Long classId, String email) {
        User member = membershipService.findMemberByEmail(email);
        GroupClass groupClass = groupClassRepository.findById(classId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Clase grupal no encontrada"));

        if (groupClass.getEstado() != GroupClassStatus.PROGRAMADA) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se pueden reservar clases con estado PROGRAMADA");
        }

        LocalDateTime classStart = LocalDateTime.of(groupClass.getFecha(), groupClass.getHoraInicio());
        if (!classStart.isAfter(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se puede reservar una clase que ya inicio");
        }

        Membership membership = membershipService.requireMembershipForDate(member.getId(), groupClass.getFecha());

        classReservationRepository.findByClaseGrupalIdAndMiembroId(classId, member.getId())
                .filter(reservation -> reservation.getEstado() != ClassReservationStatus.CANCELADA)
                .ifPresent(reservation -> {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "El miembro ya tiene una reserva para esta clase");
                });

        if (calculateAvailableSlots(groupClass) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La clase ya no tiene cupos disponibles");
        }

        validateMemberScheduleConflict(member.getId(), groupClass);
        validateMembershipClassLimit(member.getId(), membership);

        ClassReservation reservation = new ClassReservation();
        reservation.setClaseGrupal(groupClass);
        reservation.setMiembro(member);
        reservation.setFechaReserva(LocalDateTime.now());
        reservation.setEstado(ClassReservationStatus.RESERVADA);

        return toReservationResponse(classReservationRepository.save(reservation));
    }

    @Transactional
    public ClassReservationResponse cancelReservation(Long classId, String email) {
        User member = membershipService.findMemberByEmail(email);
        ClassReservation reservation = classReservationRepository.findByClaseGrupalIdAndMiembroId(classId, member.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));

        if (reservation.getEstado() != ClassReservationStatus.RESERVADA) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se pueden cancelar reservas activas");
        }

        GroupClass groupClass = reservation.getClaseGrupal();
        LocalDateTime classStart = LocalDateTime.of(groupClass.getFecha(), groupClass.getHoraInicio());
        if (!LocalDateTime.now().isBefore(classStart.minusHours(2))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se puede cancelar si faltan mas de 2 horas para la clase");
        }

        reservation.setEstado(ClassReservationStatus.CANCELADA);
        return toReservationResponse(classReservationRepository.save(reservation));
    }

    private void validateInstructorAvailability(Long instructorId, LocalDate date, LocalTime startTime, int durationMinutes) {
        LocalTime newEndTime = startTime.plusMinutes(durationMinutes);

        boolean hasConflict = groupClassRepository.findByInstructorIdAndFechaAndEstadoNot(instructorId, date, GroupClassStatus.CANCELADA)
                .stream()
                .anyMatch(groupClass -> overlaps(
                        startTime,
                        newEndTime,
                        groupClass.getHoraInicio(),
                        calculateEndTime(groupClass)
                ));

        if (hasConflict) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El instructor ya tiene otra clase en ese horario");
        }
    }

    private void validateRoomAvailability(String room, LocalDate date, LocalTime startTime, int durationMinutes) {
        LocalTime newEndTime = startTime.plusMinutes(durationMinutes);

        boolean hasConflict = groupClassRepository.findBySalaIgnoreCaseAndFechaAndEstadoNot(room, date, GroupClassStatus.CANCELADA)
                .stream()
                .anyMatch(groupClass -> overlaps(
                        startTime,
                        newEndTime,
                        groupClass.getHoraInicio(),
                        calculateEndTime(groupClass)
                ));

        if (hasConflict) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La sala no esta disponible en ese horario");
        }
    }

    private void validateMemberScheduleConflict(Long memberId, GroupClass newClass) {
        LocalTime newStart = newClass.getHoraInicio();
        LocalTime newEnd = calculateEndTime(newClass);

        boolean hasConflict = classReservationRepository.findByMiembroIdAndEstadoIn(memberId, EnumSet.of(ClassReservationStatus.RESERVADA))
                .stream()
                .map(ClassReservation::getClaseGrupal)
                .filter(groupClass -> groupClass.getFecha().equals(newClass.getFecha()))
                .anyMatch(groupClass -> overlaps(newStart, newEnd, groupClass.getHoraInicio(), calculateEndTime(groupClass)));

        if (hasConflict) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El miembro ya tiene otra reserva a la misma hora");
        }
    }

    private void validateMembershipClassLimit(Long memberId, Membership membership) {
        Integer maxClasses = membership.getPlan().getMaxClasesGrupales();
        if (maxClasses == null) {
            return;
        }

        long usedClasses = classReservationRepository.countByMiembroIdAndEstadoInAndClaseGrupalFechaBetween(
                memberId,
                ACTIVE_RESERVATION_STATUSES,
                membership.getFechaInicio(),
                membership.getFechaFin()
        );

        if (usedClasses >= maxClasses) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El miembro excede el maximo de clases grupales de su plan");
        }
    }

    private int calculateAvailableSlots(GroupClass groupClass) {
        long reserved = classReservationRepository.countByClaseGrupalIdAndEstadoIn(groupClass.getId(), ACTIVE_RESERVATION_STATUSES);
        return (int) (groupClass.getTipoClase().getCapacidadMaxima() - reserved);
    }

    private LocalTime calculateEndTime(GroupClass groupClass) {
        return groupClass.getHoraInicio().plusMinutes(groupClass.getTipoClase().getDuracionMinutos());
    }

    private boolean overlaps(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }

    private GroupClassResponse toResponse(GroupClass groupClass) {
        return new GroupClassResponse(
                groupClass.getId(),
                groupClass.getTipoClase().getId(),
                groupClass.getTipoClase().getNombre(),
                groupClass.getInstructor().getId(),
                groupClass.getInstructor().getNombre() + " " + groupClass.getInstructor().getApellido(),
                groupClass.getFecha(),
                groupClass.getHoraInicio(),
                calculateEndTime(groupClass),
                groupClass.getSala(),
                groupClass.getEstado(),
                calculateAvailableSlots(groupClass)
        );
    }

    private ClassReservationResponse toReservationResponse(ClassReservation reservation) {
        User member = reservation.getMiembro();
        return new ClassReservationResponse(
                reservation.getId(),
                reservation.getClaseGrupal().getId(),
                member.getId(),
                member.getNombre() + " " + member.getApellido(),
                reservation.getFechaReserva(),
                reservation.getEstado()
        );
    }
}
