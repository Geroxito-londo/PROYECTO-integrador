package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.checkin.AttendanceHistoryItemResponse;
import com.gymxxx.gymxxx.dto.checkin.AttendanceHistoryResponse;
import com.gymxxx.gymxxx.dto.checkin.CheckInResponse;
import com.gymxxx.gymxxx.dto.membership.MyMembershipResponse;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.CheckIn;
import com.gymxxx.gymxxx.model.Membership;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.CheckInRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class CheckInService {

    private final UserRepository userRepository;
    private final CheckInRepository checkInRepository;
    private final MembershipService membershipService;

    public CheckInService(
            UserRepository userRepository,
            CheckInRepository checkInRepository,
            MembershipService membershipService
    ) {
        this.userRepository = userRepository;
        this.checkInRepository = checkInRepository;
        this.membershipService = membershipService;
    }

    @Transactional
    public CheckInResponse registerEntry(String document) {
        User member = findMemberByDocument(document);
        MyMembershipResponse membershipView = membershipService.viewMyMembership(member.getEmail());
        Membership membership = membershipService.findMembershipForDateOrNull(member.getId(), LocalDate.now());

        if (membership == null) {
            return buildAlertResponse(member, membershipView, "El miembro no tiene una membresia activa");
        }

        if (checkInRepository.findFirstByMiembroIdAndHoraSalidaIsNullOrderByHoraEntradaDesc(member.getId()).isPresent()) {
            return buildAlertResponse(member, membershipView, "El miembro ya tiene un check-in activo");
        }

        CheckIn checkIn = new CheckIn();
        checkIn.setMiembro(member);
        checkIn.setFecha(LocalDate.now());
        checkIn.setHoraEntrada(LocalDateTime.now());

        CheckIn savedCheckIn = checkInRepository.save(checkIn);
        return new CheckInResponse(
                true,
                null,
                savedCheckIn.getId(),
                member.getId(),
                member.getNombre() + " " + member.getApellido(),
                member.getDocumento(),
                membershipView.planActual(),
                membershipView.estado(),
                savedCheckIn.getFecha(),
                savedCheckIn.getHoraEntrada(),
                null,
                null
        );
    }

    @Transactional
    public CheckInResponse registerExit(String document) {
        User member = findMemberByDocument(document);
        MyMembershipResponse membershipView = membershipService.viewMyMembership(member.getEmail());
        CheckIn checkIn = checkInRepository.findFirstByMiembroIdAndHoraSalidaIsNullOrderByHoraEntradaDesc(member.getId())
                .orElse(null);

        if (checkIn == null) {
            return buildAlertResponse(member, membershipView, "El miembro no tiene un check-in activo");
        }

        checkIn.setHoraSalida(LocalDateTime.now());
        CheckIn savedCheckIn = checkInRepository.save(checkIn);
        Long durationMinutes = ChronoUnit.MINUTES.between(savedCheckIn.getHoraEntrada(), savedCheckIn.getHoraSalida());

        Membership membership = membershipService.findMembershipForDateOrNull(member.getId(), savedCheckIn.getFecha());

        return new CheckInResponse(
                true,
                null,
                savedCheckIn.getId(),
                member.getId(),
                member.getNombre() + " " + member.getApellido(),
                member.getDocumento(),
                membership == null ? membershipView.planActual() : membership.getPlan().getNombre(),
                membershipView.estado(),
                savedCheckIn.getFecha(),
                savedCheckIn.getHoraEntrada(),
                savedCheckIn.getHoraSalida(),
                durationMinutes
        );
    }

    @Transactional(readOnly = true)
    public AttendanceHistoryResponse viewMyHistory(String email) {
        User member = userRepository.findByEmailAndRol(email, Role.MIEMBRO)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(1);

        List<AttendanceHistoryItemResponse> history = checkInRepository.findByMiembroIdAndFechaBetweenOrderByFechaDescHoraEntradaDesc(
                        member.getId(),
                        startDate,
                        endDate
                ).stream()
                .map(checkIn -> new AttendanceHistoryItemResponse(
                        checkIn.getFecha(),
                        checkIn.getHoraEntrada(),
                        checkIn.getHoraSalida(),
                        checkIn.getHoraSalida() == null ? null : ChronoUnit.MINUTES.between(checkIn.getHoraEntrada(), checkIn.getHoraSalida())
                ))
                .toList();

        return new AttendanceHistoryResponse(history.size(), history);
    }

    private User findMemberByDocument(String document) {
        return userRepository.findByDocumentoAndRol(document.trim(), Role.MIEMBRO)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));
    }

    private CheckInResponse buildAlertResponse(User member, MyMembershipResponse membershipView, String alert) {
        return new CheckInResponse(
                false,
                alert,
                null,
                member.getId(),
                member.getNombre() + " " + member.getApellido(),
                member.getDocumento(),
                membershipView.planActual(),
                membershipView.estado(),
                LocalDate.now(),
                null,
                null,
                null
        );
    }
}
