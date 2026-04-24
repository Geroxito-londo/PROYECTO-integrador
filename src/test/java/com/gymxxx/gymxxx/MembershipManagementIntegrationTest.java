package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.membership.AssignMembershipRequest;
import com.gymxxx.gymxxx.dto.membership.CancelMembershipRequest;
import com.gymxxx.gymxxx.dto.membership.RenewMembershipRequest;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.model.Membership;
import com.gymxxx.gymxxx.model.MembershipPlan;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.MembershipPlanRepository;
import com.gymxxx.gymxxx.repository.MembershipRepository;
import com.gymxxx.gymxxx.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MembershipManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Test
    @WithMockUser(roles = "RECEPCION")
    void assignMembershipShouldStartAfterCurrentMembershipEnds() throws Exception {
        User member = findSeedMember();
        MembershipPlan basicPlan = findPlanByName("Plan Basico");

        Membership currentMembership = new Membership();
        currentMembership.setMiembro(member);
        currentMembership.setPlan(basicPlan);
        currentMembership.setFechaInicio(LocalDate.now().minusDays(10));
        currentMembership.setFechaFin(LocalDate.now().plusDays(10));
        currentMembership.setEstado(MembershipStatus.ACTIVA);
        currentMembership.setMetodoPago("EFECTIVO");
        currentMembership.setReferenciaPago("PAGO-001");
        membershipRepository.save(currentMembership);

        AssignMembershipRequest request = new AssignMembershipRequest(
                member.getId(),
                basicPlan.getId(),
                LocalDate.now(),
                "TARJETA",
                "PAGO-002"
        );

        mockMvc.perform(post("/api/reception/memberships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVA"))
                .andExpect(jsonPath("$.plan_nombre").value("Plan Basico"))
                .andExpect(jsonPath("$.fecha_inicio").value(LocalDate.now().plusDays(11).toString()))
                .andExpect(jsonPath("$.fecha_fin").value(LocalDate.now().plusDays(40).toString()));
    }

    @Test
    @WithMockUser(roles = "RECEPCION")
    void renewMembershipShouldAllowPlanChangeWhenExpiringSoon() throws Exception {
        User member = findSeedMember();
        MembershipPlan basicPlan = findPlanByName("Plan Basico");
        MembershipPlan plusPlan = findPlanByName("Plan Plus");

        Membership expiringMembership = new Membership();
        expiringMembership.setMiembro(member);
        expiringMembership.setPlan(basicPlan);
        expiringMembership.setFechaInicio(LocalDate.now().minusDays(23));
        expiringMembership.setFechaFin(LocalDate.now().plusDays(6));
        expiringMembership.setEstado(MembershipStatus.ACTIVA);
        expiringMembership.setMetodoPago("EFECTIVO");
        expiringMembership.setReferenciaPago("PAGO-010");
        membershipRepository.save(expiringMembership);

        RenewMembershipRequest request = new RenewMembershipRequest(
                member.getId(),
                plusPlan.getId(),
                "TRANSFERENCIA",
                "PAGO-011"
        );

        mockMvc.perform(post("/api/reception/memberships/renew")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plan_nombre").value("Plan Plus"))
                .andExpect(jsonPath("$.fecha_inicio").value(LocalDate.now().plusDays(7).toString()))
                .andExpect(jsonPath("$.fecha_fin").value(LocalDate.now().plusDays(36).toString()));
    }

    @Test
    @WithMockUser(username = "miembro@gymxxx.com", roles = "MIEMBRO")
    void memberShouldViewOwnCurrentMembership() throws Exception {
        User member = findSeedMember();
        MembershipPlan basicPlan = findPlanByName("Plan Basico");

        Membership currentMembership = new Membership();
        currentMembership.setMiembro(member);
        currentMembership.setPlan(basicPlan);
        currentMembership.setFechaInicio(LocalDate.now().minusDays(2));
        currentMembership.setFechaFin(LocalDate.now().plusDays(27));
        currentMembership.setEstado(MembershipStatus.ACTIVA);
        currentMembership.setMetodoPago("EFECTIVO");
        currentMembership.setReferenciaPago("PAGO-020");
        membershipRepository.save(currentMembership);

        mockMvc.perform(get("/api/member/membership/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACTIVA"))
                .andExpect(jsonPath("$.plan_actual").value("Plan Basico"))
                .andExpect(jsonPath("$.clases_grupales_disponibles").value(4))
                .andExpect(jsonPath("$.clases_grupales_usadas").value(0));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldCancelMembership() throws Exception {
        User member = findSeedMember();
        MembershipPlan basicPlan = findPlanByName("Plan Basico");

        Membership membership = new Membership();
        membership.setMiembro(member);
        membership.setPlan(basicPlan);
        membership.setFechaInicio(LocalDate.now());
        membership.setFechaFin(LocalDate.now().plusDays(29));
        membership.setEstado(MembershipStatus.ACTIVA);
        membership.setMetodoPago("EFECTIVO");
        membership.setReferenciaPago("PAGO-030");
        Membership savedMembership = membershipRepository.save(membership);

        CancelMembershipRequest request = new CancelMembershipRequest("Solicitud del miembro");

        mockMvc.perform(put("/api/admin/memberships/{membershipId}/cancel", savedMembership.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"))
                .andExpect(jsonPath("$.motivo_cancelacion").value("Solicitud del miembro"));
    }

    private User findSeedMember() {
        return userRepository.findByEmail("miembro@gymxxx.com")
                .orElseThrow();
    }

    private MembershipPlan findPlanByName(String name) {
        return membershipPlanRepository.findAll().stream()
                .filter(plan -> name.equals(plan.getNombre()))
                .findFirst()
                .orElseThrow();
    }
}
