package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.membership.AssignMembershipRequest;
import com.gymxxx.gymxxx.dto.membership.CancelMembershipRequest;
import com.gymxxx.gymxxx.dto.membership.MembershipResponse;
import com.gymxxx.gymxxx.dto.membership.MyMembershipResponse;
import com.gymxxx.gymxxx.dto.membership.RenewMembershipRequest;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.enums.Role;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.repository.ClassReservationRepository;
import com.gymxxx.gymxxx.model.Membership;
import com.gymxxx.gymxxx.model.MembershipPlan;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.MembershipPlanRepository;
import com.gymxxx.gymxxx.repository.MembershipRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Comparator;
import java.util.List;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final ClassReservationRepository classReservationRepository;

    public MembershipService(
            MembershipRepository membershipRepository,
            UserRepository userRepository,
            MembershipPlanRepository membershipPlanRepository,
            ClassReservationRepository classReservationRepository
    ) {
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.membershipPlanRepository = membershipPlanRepository;
        this.classReservationRepository = classReservationRepository;
    }

    @Transactional
    public MembershipResponse assignMembership(AssignMembershipRequest request) {
        User miembro = findMember(request.miembroId());
        MembershipPlan plan = findActivePlan(request.planId());
        LocalDate today = LocalDate.now();

        LocalDate effectiveStart = request.fechaInicio();
        Membership latestCurrentOrFuture = findLatestCurrentOrFutureMembership(miembro.getId(), today);
        if (latestCurrentOrFuture != null) {
            effectiveStart = latestCurrentOrFuture.getFechaFin().plusDays(1);
        }

        Membership membership = new Membership();
        membership.setMiembro(miembro);
        membership.setPlan(plan);
        membership.setFechaInicio(effectiveStart);
        membership.setFechaFin(calculateEndDate(effectiveStart, plan.getDuracionDias()));
        membership.setEstado(MembershipStatus.ACTIVA);
        membership.setMetodoPago(request.metodoPago().trim());
        membership.setReferenciaPago(request.referenciaPago().trim());

        Membership savedMembership = membershipRepository.save(membership);
        recalculateMemberStatus(miembro);
        return toResponse(savedMembership);
    }

    @Transactional
    public MembershipResponse renewMembership(RenewMembershipRequest request) {
        User miembro = findMember(request.miembroId());
        Membership latestMembership = membershipRepository.findByMiembroIdOrderByFechaInicioDesc(miembro.getId())
                .stream()
                .filter(membership -> membership.getEstado() != MembershipStatus.CANCELADA)
                .max(Comparator.comparing(Membership::getFechaFin))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El miembro no tiene membresias para renovar"));

        LocalDate today = LocalDate.now();
        LocalDate previousEndDate = latestMembership.getFechaFin();

        boolean expiresInNextSevenDays = !previousEndDate.isBefore(today) && !previousEndDate.isAfter(today.plusDays(7));
        boolean expiredInLastThirtyDays = previousEndDate.isBefore(today) && !previousEndDate.isBefore(today.minusDays(30));
        if (!expiresInNextSevenDays && !expiredInLastThirtyDays) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden renovar membresias que vencen en los proximos 7 dias o vencidas hace maximo 30 dias"
            );
        }

        MembershipPlan plan = request.planId() == null ? latestMembership.getPlan() : findActivePlan(request.planId());
        LocalDate newStartDate = previousEndDate.isBefore(today) ? today : previousEndDate.plusDays(1);

        Membership membership = new Membership();
        membership.setMiembro(miembro);
        membership.setPlan(plan);
        membership.setFechaInicio(newStartDate);
        membership.setFechaFin(calculateEndDate(newStartDate, plan.getDuracionDias()));
        membership.setEstado(MembershipStatus.ACTIVA);
        membership.setMetodoPago(request.metodoPago().trim());
        membership.setReferenciaPago(request.referenciaPago().trim());

        Membership savedMembership = membershipRepository.save(membership);
        recalculateMemberStatus(miembro);
        return toResponse(savedMembership);
    }

    @Transactional
    public MembershipResponse cancelMembership(Long membershipId, CancelMembershipRequest request) {
        Membership membership = membershipRepository.findById(membershipId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Membresia no encontrada"));

        membership.setEstado(MembershipStatus.CANCELADA);
        membership.setFechaCancelacion(LocalDate.now());
        membership.setMotivoCancelacion(request.motivoCancelacion().trim());

        Membership savedMembership = membershipRepository.save(membership);
        recalculateMemberStatus(savedMembership.getMiembro());
        return toResponse(savedMembership);
    }

    @Transactional
    public MyMembershipResponse viewMyMembership(String email) {
        User miembro = userRepository.findByEmailAndRol(email, Role.MIEMBRO)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));

        recalculateMemberStatus(miembro);

        LocalDate today = LocalDate.now();
        Membership currentMembership = membershipRepository.findByMiembroIdAndEstadoOrderByFechaFinDesc(miembro.getId(), MembershipStatus.ACTIVA)
                .stream()
                .filter(membership -> !today.isBefore(membership.getFechaInicio()) && !today.isAfter(membership.getFechaFin()))
                .findFirst()
                .orElse(null);

        if (currentMembership == null) {
            return new MyMembershipResponse(
                    miembro.getEstadoMembresia(),
                    null,
                    null,
                    null,
                    0,
                    null,
                    0
            );
        }

        Integer availableClasses = currentMembership.getPlan().getMaxClasesGrupales();
        int usedClasses = (int) classReservationRepository.countByMiembroIdAndEstadoInAndClaseGrupalFechaBetween(
                miembro.getId(),
                EnumSet.of(ClassReservationStatus.RESERVADA, ClassReservationStatus.ASISTIO, ClassReservationStatus.NO_ASISTIO),
                currentMembership.getFechaInicio(),
                currentMembership.getFechaFin()
        );
        long remainingDays = ChronoUnit.DAYS.between(today, currentMembership.getFechaFin()) + 1;

        return new MyMembershipResponse(
                MembershipStatus.ACTIVA,
                currentMembership.getPlan().getNombre(),
                currentMembership.getFechaInicio(),
                currentMembership.getFechaFin(),
                Math.max(remainingDays, 0),
                availableClasses,
                usedClasses
        );
    }

    public User findMemberByEmail(String email) {
        return userRepository.findByEmailAndRol(email, Role.MIEMBRO)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));
    }

    public Membership requireMembershipForDate(Long memberId, LocalDate targetDate) {
        return membershipRepository.findByMiembroIdAndEstadoOrderByFechaFinDesc(memberId, MembershipStatus.ACTIVA)
                .stream()
                .filter(membership -> !targetDate.isBefore(membership.getFechaInicio()) && !targetDate.isAfter(membership.getFechaFin()))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El miembro no tiene una membresia activa para esa fecha"));
    }

    public Membership findMembershipForDateOrNull(Long memberId, LocalDate targetDate) {
        return membershipRepository.findByMiembroIdAndEstadoOrderByFechaFinDesc(memberId, MembershipStatus.ACTIVA)
                .stream()
                .filter(membership -> !targetDate.isBefore(membership.getFechaInicio()) && !targetDate.isAfter(membership.getFechaFin()))
                .findFirst()
                .orElse(null);
    }

    private User findMember(Long memberId) {
        return userRepository.findByIdAndRol(memberId, Role.MIEMBRO)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Miembro no encontrado"));
    }

    private MembershipPlan findActivePlan(Long planId) {
        return membershipPlanRepository.findById(planId)
                .filter(MembershipPlan::isActivo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan activo no encontrado"));
    }

    private LocalDate calculateEndDate(LocalDate startDate, Integer durationDays) {
        return startDate.plusDays(durationDays.longValue() - 1);
    }

    private Membership findLatestCurrentOrFutureMembership(Long memberId, LocalDate today) {
        return membershipRepository.findByMiembroIdAndEstadoOrderByFechaFinDesc(memberId, MembershipStatus.ACTIVA)
                .stream()
                .filter(membership -> !membership.getFechaFin().isBefore(today))
                .max(Comparator.comparing(Membership::getFechaFin))
                .orElse(null);
    }

    private void recalculateMemberStatus(User miembro) {
        List<Membership> memberships = membershipRepository.findByMiembroIdOrderByFechaInicioDesc(miembro.getId());
        LocalDate today = LocalDate.now();

        boolean hasCurrentActive = memberships.stream()
                .anyMatch(membership -> membership.getEstado() == MembershipStatus.ACTIVA
                        && !today.isBefore(membership.getFechaInicio())
                        && !today.isAfter(membership.getFechaFin()));

        boolean hasFutureActive = memberships.stream()
                .anyMatch(membership -> membership.getEstado() == MembershipStatus.ACTIVA
                        && membership.getFechaInicio().isAfter(today));

        boolean hasExpired = memberships.stream()
                .anyMatch(membership -> membership.getEstado() == MembershipStatus.ACTIVA
                        && membership.getFechaFin().isBefore(today));

        boolean hasCancelled = memberships.stream()
                .anyMatch(membership -> membership.getEstado() == MembershipStatus.CANCELADA);

        if (hasCurrentActive) {
            miembro.setEstadoMembresia(MembershipStatus.ACTIVA);
        } else if (hasFutureActive) {
            miembro.setEstadoMembresia(MembershipStatus.PENDIENTE);
        } else if (hasExpired) {
            miembro.setEstadoMembresia(MembershipStatus.VENCIDA);
        } else if (hasCancelled) {
            miembro.setEstadoMembresia(MembershipStatus.CANCELADA);
        } else {
            miembro.setEstadoMembresia(MembershipStatus.PENDIENTE);
        }

        userRepository.save(miembro);
    }

    private MembershipResponse toResponse(Membership membership) {
        User miembro = membership.getMiembro();
        MembershipPlan plan = membership.getPlan();

        return new MembershipResponse(
                membership.getId(),
                miembro.getId(),
                miembro.getNombre() + " " + miembro.getApellido(),
                plan.getId(),
                plan.getNombre(),
                membership.getFechaInicio(),
                membership.getFechaFin(),
                membership.getEstado(),
                membership.getMetodoPago(),
                membership.getReferenciaPago(),
                membership.getFechaCancelacion(),
                membership.getMotivoCancelacion()
        );
    }
}
