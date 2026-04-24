package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.groupclass.AttendanceItemRequest;
import com.gymxxx.gymxxx.dto.groupclass.AttendanceRequest;
import com.gymxxx.gymxxx.dto.groupclass.EnrolledMemberResponse;
import com.gymxxx.gymxxx.dto.groupclass.InstructorClassResponse;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.enums.GroupClassStatus;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.ClassReservation;
import com.gymxxx.gymxxx.model.GroupClass;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.ClassReservationRepository;
import com.gymxxx.gymxxx.repository.GroupClassRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

@Service
public class InstructorClassService {

    private static final EnumSet<ClassReservationStatus> REGISTERED_STATUSES =
            EnumSet.of(ClassReservationStatus.RESERVADA, ClassReservationStatus.ASISTIO, ClassReservationStatus.NO_ASISTIO);

    private final GroupClassRepository groupClassRepository;
    private final ClassReservationRepository classReservationRepository;
    private final UserRepository userRepository;

    public InstructorClassService(
            GroupClassRepository groupClassRepository,
            ClassReservationRepository classReservationRepository,
            UserRepository userRepository
    ) {
        this.groupClassRepository = groupClassRepository;
        this.classReservationRepository = classReservationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<InstructorClassResponse> viewMyClasses(String email) {
        User instructor = findInstructor(email);
        LocalDate minDate = LocalDate.now().minusDays(7);

        return groupClassRepository.findByInstructorIdOrderByFechaAscHoraInicioAsc(instructor.getId())
                .stream()
                .filter(groupClass -> !groupClass.getFecha().isBefore(minDate))
                .map(this::toInstructorResponse)
                .toList();
    }

    @Transactional
    public InstructorClassResponse registerAttendance(Long classId, AttendanceRequest request, String email) {
        User instructor = findInstructor(email);
        GroupClass groupClass = groupClassRepository.findById(classId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Clase grupal no encontrada"));

        if (!groupClass.getInstructor().getId().equals(instructor.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo el instructor asignado puede registrar asistencia");
        }

        if (!groupClass.getFecha().equals(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se puede registrar asistencia el dia de la clase");
        }

        for (AttendanceItemRequest item : request.asistencias()) {
            if (item.estado() != ClassReservationStatus.ASISTIO && item.estado() != ClassReservationStatus.NO_ASISTIO) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La asistencia solo puede marcarse como ASISTIO o NO_ASISTIO");
            }

            ClassReservation reservation = classReservationRepository.findById(item.reservaId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));

            if (!reservation.getClaseGrupal().getId().equals(groupClass.getId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La reserva no pertenece a la clase indicada");
            }

            reservation.setEstado(item.estado());
            classReservationRepository.save(reservation);
        }

        groupClass.setEstado(GroupClassStatus.COMPLETADA);
        groupClassRepository.save(groupClass);

        return toInstructorResponse(groupClass);
    }

    private User findInstructor(String email) {
        return userRepository.findByEmailAndRol(email, Role.INSTRUCTOR)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Instructor no encontrado"));
    }

    private InstructorClassResponse toInstructorResponse(GroupClass groupClass) {
        List<ClassReservation> reservations = classReservationRepository.findByClaseGrupalIdOrderByMiembroNombreAscMiembroApellidoAsc(groupClass.getId())
                .stream()
                .filter(reservation -> reservation.getEstado() != ClassReservationStatus.CANCELADA)
                .toList();

        List<EnrolledMemberResponse> enrolledMembers = reservations.stream()
                .map(reservation -> new EnrolledMemberResponse(
                        reservation.getId(),
                        reservation.getMiembro().getId(),
                        reservation.getMiembro().getNombre() + " " + reservation.getMiembro().getApellido(),
                        reservation.getMiembro().getDocumento(),
                        reservation.getEstado()
                ))
                .toList();

        return new InstructorClassResponse(
                groupClass.getId(),
                groupClass.getTipoClase().getNombre(),
                groupClass.getFecha(),
                groupClass.getHoraInicio(),
                calculateEndTime(groupClass),
                groupClass.getSala(),
                groupClass.getEstado(),
                reservations.stream().filter(reservation -> REGISTERED_STATUSES.contains(reservation.getEstado())).count(),
                enrolledMembers
        );
    }

    private LocalTime calculateEndTime(GroupClass groupClass) {
        return groupClass.getHoraInicio().plusMinutes(groupClass.getTipoClase().getDuracionMinutos());
    }
}
