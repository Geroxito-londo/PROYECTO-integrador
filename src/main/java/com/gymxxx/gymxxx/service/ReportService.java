package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.report.AttendanceReportResponse;
import com.gymxxx.gymxxx.dto.report.MembershipReportResponse;
import com.gymxxx.gymxxx.dto.report.PlanIncomeResponse;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.model.CheckIn;
import com.gymxxx.gymxxx.model.Membership;
import com.gymxxx.gymxxx.repository.CheckInRepository;
import com.gymxxx.gymxxx.repository.MembershipRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final CheckInRepository checkInRepository;
    private final MembershipRepository membershipRepository;

    public ReportService(CheckInRepository checkInRepository, MembershipRepository membershipRepository) {
        this.checkInRepository = checkInRepository;
        this.membershipRepository = membershipRepository;
    }

    public AttendanceReportResponse buildAttendanceReport(LocalDate startDate, LocalDate endDate) {
        var checkIns = checkInRepository.findByFechaBetweenOrderByHoraEntradaAsc(startDate, endDate);
        long totalCheckIns = checkIns.size();
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double averageDaily = totalDays <= 0 ? 0 : (double) totalCheckIns / totalDays;

        LocalTime peakHour = checkIns.stream()
                .collect(Collectors.groupingBy(checkIn -> checkIn.getHoraEntrada().toLocalTime().withMinute(0).withSecond(0).withNano(0), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        LocalDate busiestDay = checkIns.stream()
                .collect(Collectors.groupingBy(CheckIn::getFecha, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        return new AttendanceReportResponse(totalCheckIns, averageDaily, peakHour, busiestDay);
    }

    public MembershipReportResponse buildMembershipReport(LocalDate startDate, LocalDate endDate) {
        var memberships = membershipRepository.findAll();
        LocalDate today = LocalDate.now();

        long totalActiveMemberships = memberships.stream()
                .filter(membership -> membership.getEstado() == MembershipStatus.ACTIVA)
                .filter(membership -> !today.isBefore(membership.getFechaInicio()) && !today.isAfter(membership.getFechaFin()))
                .count();

        long expiringInNextSevenDays = memberships.stream()
                .filter(membership -> membership.getEstado() == MembershipStatus.ACTIVA)
                .filter(membership -> !membership.getFechaFin().isBefore(today) && !membership.getFechaFin().isAfter(today.plusDays(7)))
                .count();

        long expiredLastMonth = memberships.stream()
                .filter(membership -> membership.getEstado() == MembershipStatus.ACTIVA)
                .filter(membership -> membership.getFechaFin().isBefore(today))
                .filter(membership -> !membership.getFechaFin().isBefore(today.minusDays(30)))
                .count();

        var incomesByPlan = memberships.stream()
                .filter(membership -> !membership.getFechaInicio().isBefore(startDate) && !membership.getFechaInicio().isAfter(endDate))
                .collect(Collectors.groupingBy(membership -> membership.getPlan().getNombre(),
                        Collectors.mapping(membership -> membership.getPlan().getPrecio(),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))))
                .entrySet().stream()
                .map(entry -> new PlanIncomeResponse(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(PlanIncomeResponse::plan))
                .toList();

        return new MembershipReportResponse(
                totalActiveMemberships,
                expiringInNextSevenDays,
                expiredLastMonth,
                incomesByPlan
        );
    }
}
