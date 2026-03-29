package com.gymxxx.gymxxx.service;

import com.gymxxx.gymxxx.dto.plan.MembershipPlanRequest;
import com.gymxxx.gymxxx.dto.plan.MembershipPlanResponse;
import com.gymxxx.gymxxx.exception.ApiException;
import com.gymxxx.gymxxx.model.MembershipPlan;
import com.gymxxx.gymxxx.repository.MembershipPlanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;

    public MembershipPlanService(MembershipPlanRepository membershipPlanRepository) {
        this.membershipPlanRepository = membershipPlanRepository;
    }

    @Transactional
    public MembershipPlanResponse create(MembershipPlanRequest request) {
        MembershipPlan membershipPlan = new MembershipPlan();
        applyRequest(request, membershipPlan);
        membershipPlan.setActivo(true);
        return toResponse(membershipPlanRepository.save(membershipPlan));
    }

    public List<MembershipPlanResponse> listActivePlans() {
        return membershipPlanRepository.findAllByActivoTrueOrderByPrecioAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MembershipPlanResponse update(Long planId, MembershipPlanRequest request) {
        MembershipPlan membershipPlan = membershipPlanRepository.findById(planId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan no encontrado"));

        applyRequest(request, membershipPlan);
        return toResponse(membershipPlanRepository.save(membershipPlan));
    }

    @Transactional
    public MembershipPlanResponse deactivate(Long planId) {
        MembershipPlan membershipPlan = membershipPlanRepository.findById(planId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Plan no encontrado"));

        membershipPlan.setActivo(false);
        return toResponse(membershipPlanRepository.save(membershipPlan));
    }

    private void applyRequest(MembershipPlanRequest request, MembershipPlan membershipPlan) {
        membershipPlan.setNombre(request.nombre().trim());
        membershipPlan.setDescripcion(request.descripcion().trim());
        membershipPlan.setDuracionDias(request.duracionDias());
        membershipPlan.setPrecio(request.precio());
        membershipPlan.setMaxClasesGrupales(request.maxClasesGrupales());
        membershipPlan.setIncluyeCasillero(request.incluyeCasillero());
    }

    private MembershipPlanResponse toResponse(MembershipPlan membershipPlan) {
        return new MembershipPlanResponse(
                membershipPlan.getId(),
                membershipPlan.getNombre(),
                membershipPlan.getDescripcion(),
                membershipPlan.getDuracionDias(),
                membershipPlan.getPrecio(),
                membershipPlan.getMaxClasesGrupales(),
                membershipPlan.isIncluyeCasillero(),
                membershipPlan.isActivo()
        );
    }
}
