package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.checkin.DocumentLookupRequest;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.enums.GroupClassStatus;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.model.ClassReservation;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.model.GroupClass;
import com.gymxxx.gymxxx.model.Membership;
import com.gymxxx.gymxxx.model.MembershipPlan;
import com.gymxxx.gymxxx.model.User;
import com.gymxxx.gymxxx.repository.ClassReservationRepository;
import com.gymxxx.gymxxx.repository.ClassTypeRepository;
import com.gymxxx.gymxxx.repository.GroupClassRepository;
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
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CheckInReportMetricsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

    @Autowired
    private ClassTypeRepository classTypeRepository;

    @Autowired
    private GroupClassRepository groupClassRepository;

    @Autowired
    private ClassReservationRepository classReservationRepository;

    @Test
    @WithMockUser(roles = "RECEPCION")
    void receptionShouldCheckInAndCheckOutMember() throws Exception {
        User member = findMember();
        createCurrentMembership(member);

        DocumentLookupRequest request = new DocumentLookupRequest(member.getDocumento());

        mockMvc.perform(post("/api/reception/check-ins/entry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registro_realizado").value(true))
                .andExpect(jsonPath("$.estado_membresia").value("ACTIVA"));

        mockMvc.perform(post("/api/reception/check-ins/exit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registro_realizado").value(true))
                .andExpect(jsonPath("$.duracion_minutos").isNumber());
    }

    @Test
    @WithMockUser(username = "miembro@gymxxx.com", roles = "MIEMBRO")
    void memberShouldViewAttendanceHistory() throws Exception {
        User member = findMember();
        createCurrentMembership(member);

        mockMvc.perform(post("/api/reception/check-ins/entry")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("recepcion@gymxxx.com").roles("RECEPCION"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DocumentLookupRequest(member.getDocumento()))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/reception/check-ins/exit")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("recepcion@gymxxx.com").roles("RECEPCION"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DocumentLookupRequest(member.getDocumento()))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/member/check-ins/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_visitas_mes").value(1))
                .andExpect(jsonPath("$.historial[0].fecha").value(LocalDate.now().toString()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldViewReportsAndPublicMetricsShouldReflectData() throws Exception {
        User member = findMember();
        User secondMember = createMember("reporte@gymxxx.com", "REP-001");
        User instructor = findInstructor();
        MembershipPlan plan = membershipPlanRepository.findAll().get(0);
        createMembership(member, plan, LocalDate.now().minusDays(2), LocalDate.now().plusDays(5), MembershipStatus.ACTIVA);
        createMembership(secondMember, plan, LocalDate.now().minusDays(20), LocalDate.now().minusDays(1), MembershipStatus.ACTIVA);

        ClassType yoga = findClassType("Yoga");
        GroupClass scheduled = createGroupClass(yoga, instructor, LocalDate.now(), LocalTime.of(9, 0), GroupClassStatus.PROGRAMADA);
        GroupClass completed = createGroupClass(yoga, instructor, LocalDate.now(), LocalTime.of(11, 0), GroupClassStatus.COMPLETADA);
        createReservation(scheduled, member, ClassReservationStatus.RESERVADA);
        createReservation(completed, member, ClassReservationStatus.ASISTIO);

        mockMvc.perform(post("/api/reception/check-ins/entry")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("recepcion@gymxxx.com").roles("RECEPCION"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DocumentLookupRequest(member.getDocumento()))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/reports/attendance")
                        .param("fecha_inicio", LocalDate.now().minusDays(1).toString())
                        .param("fecha_fin", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_check_ins").value(1));

        mockMvc.perform(get("/api/admin/reports/memberships")
                        .param("fecha_inicio", LocalDate.now().minusDays(30).toString())
                        .param("fecha_fin", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_membresias_activas").value(1))
                .andExpect(jsonPath("$.por_vencer_proximos_7_dias").value(1))
                .andExpect(jsonPath("$.vencidas_ultimo_mes").value(1))
                .andExpect(jsonPath("$.ingresos_por_plan[0].plan").value(plan.getNombre()));

        mockMvc.perform(get("/api/v1/metrics/occupancy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.miembros_actualmente_en_gimnasio").value(1));

        mockMvc.perform(get("/api/v1/metrics/classes/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total_clases_hoy").value(2))
                .andExpect(jsonPath("$.programadas").value(1))
                .andExpect(jsonPath("$.completadas").value(1))
                .andExpect(jsonPath("$.reservas_activas").value(2));
    }

    private User findMember() {
        return userRepository.findByEmail("miembro@gymxxx.com").orElseThrow();
    }

    private User findInstructor() {
        return userRepository.findByEmail("instructor@gymxxx.com").orElseThrow();
    }

    private ClassType findClassType(String name) {
        return classTypeRepository.findAll().stream()
                .filter(type -> name.equals(type.getNombre()))
                .findFirst()
                .orElseThrow();
    }

    private void createCurrentMembership(User member) {
        if (membershipRepository.findByMiembroIdOrderByFechaInicioDesc(member.getId()).isEmpty()) {
            createMembership(member, membershipPlanRepository.findAll().get(0), LocalDate.now().minusDays(1), LocalDate.now().plusDays(10), MembershipStatus.ACTIVA);
        } else {
            member.setEstadoMembresia(MembershipStatus.ACTIVA);
            userRepository.save(member);
        }
    }

    private Membership createMembership(User member, MembershipPlan plan, LocalDate start, LocalDate end, MembershipStatus status) {
        Membership membership = new Membership();
        membership.setMiembro(member);
        membership.setPlan(plan);
        membership.setFechaInicio(start);
        membership.setFechaFin(end);
        membership.setEstado(status);
        membership.setMetodoPago("EFECTIVO");
        membership.setReferenciaPago("PAY-" + member.getDocumento() + "-" + start);
        Membership savedMembership = membershipRepository.save(membership);
        member.setEstadoMembresia(status == MembershipStatus.ACTIVA && !LocalDate.now().isBefore(start) && !LocalDate.now().isAfter(end)
                ? MembershipStatus.ACTIVA
                : (end.isBefore(LocalDate.now()) ? MembershipStatus.VENCIDA : status));
        userRepository.save(member);
        return savedMembership;
    }

    private User createMember(String email, String document) {
        User user = new User();
        user.setNombre("Miembro");
        user.setApellido("Reporte");
        user.setDocumento(document);
        user.setEmail(email);
        user.setTelefono("3009999999");
        user.setFechaNacimiento(LocalDate.of(1998, 1, 1));
        user.setContactoEmergencia("Contacto");
        user.setPassword("x");
        user.setRol(com.gymxxx.gymxxx.enums.Role.MIEMBRO);
        user.setEstadoMembresia(MembershipStatus.PENDIENTE);
        return userRepository.save(user);
    }

    private GroupClass createGroupClass(ClassType classType, User instructor, LocalDate date, LocalTime start, GroupClassStatus status) {
        GroupClass groupClass = new GroupClass();
        groupClass.setTipoClase(classType);
        groupClass.setInstructor(instructor);
        groupClass.setFecha(date);
        groupClass.setHoraInicio(start);
        groupClass.setSala("Sala " + start.getHour());
        groupClass.setEstado(status);
        return groupClassRepository.save(groupClass);
    }

    private void createReservation(GroupClass groupClass, User member, ClassReservationStatus status) {
        ClassReservation reservation = new ClassReservation();
        reservation.setClaseGrupal(groupClass);
        reservation.setMiembro(member);
        reservation.setFechaReserva(LocalDateTime.now().minusHours(1));
        reservation.setEstado(status);
        classReservationRepository.save(reservation);
    }
}
