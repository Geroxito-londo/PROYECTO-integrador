package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.groupclass.AttendanceRequest;
import com.gymxxx.gymxxx.dto.groupclass.AttendanceItemRequest;
import com.gymxxx.gymxxx.dto.groupclass.ScheduleGroupClassRequest;
import com.gymxxx.gymxxx.enums.ClassReservationStatus;
import com.gymxxx.gymxxx.enums.GroupClassStatus;
import com.gymxxx.gymxxx.enums.MembershipStatus;
import com.gymxxx.gymxxx.model.ClassReservation;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.model.GroupClass;
import com.gymxxx.gymxxx.model.Membership;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GroupClassFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClassTypeRepository classTypeRepository;

    @Autowired
    private GroupClassRepository groupClassRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

    @Autowired
    private ClassReservationRepository classReservationRepository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldScheduleClassAndRejectInstructorOverlap() throws Exception {
        User instructor = findInstructor();
        ClassType yoga = findClassType("Yoga");

        ScheduleGroupClassRequest request = new ScheduleGroupClassRequest(
                yoga.getId(),
                instructor.getId(),
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                "Sala A"
        );

        mockMvc.perform(post("/api/admin/group-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo_clase").value("Yoga"))
                .andExpect(jsonPath("$.estado").value("PROGRAMADA"));

        ScheduleGroupClassRequest conflictingRequest = new ScheduleGroupClassRequest(
                yoga.getId(),
                instructor.getId(),
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 30),
                "Sala B"
        );

        mockMvc.perform(post("/api/admin/group-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(conflictingRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El instructor ya tiene otra clase en ese horario"));
    }

    @Test
    @WithMockUser(username = "miembro@gymxxx.com", roles = "MIEMBRO")
    void memberShouldViewReserveAndCancelClass() throws Exception {
        User member = findMember();
        User instructor = findInstructor();
        ClassType spinning = findClassType("Spinning");
        createActiveMembership(member);

        GroupClass groupClass = new GroupClass();
        groupClass.setTipoClase(spinning);
        groupClass.setInstructor(instructor);
        groupClass.setFecha(LocalDate.now().plusDays(1));
        groupClass.setHoraInicio(LocalTime.of(10, 0));
        groupClass.setSala("Sala C");
        groupClass.setEstado(GroupClassStatus.PROGRAMADA);
        GroupClass savedClass = groupClassRepository.save(groupClass);

        mockMvc.perform(get("/api/member/group-classes/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo_clase").value("Spinning"))
                .andExpect(jsonPath("$[0].cupos_disponibles").value(spinning.getCapacidadMaxima()));

        MvcResult reserveResult = mockMvc.perform(post("/api/member/group-classes/{classId}/reservations", savedClass.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("RESERVADA"))
                .andReturn();

        JsonNode reservationNode = objectMapper.readTree(reserveResult.getResponse().getContentAsString());
        long reservationId = reservationNode.get("id").asLong();

        mockMvc.perform(put("/api/member/group-classes/{classId}/reservations/cancel", savedClass.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        ClassReservation reservation = classReservationRepository.findById(reservationId).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(ClassReservationStatus.CANCELADA, reservation.getEstado());
    }

    @Test
    @WithMockUser(username = "instructor@gymxxx.com", roles = "INSTRUCTOR")
    void instructorShouldViewOwnClassesAndRegisterAttendance() throws Exception {
        User member = findMember();
        User instructor = findInstructor();
        ClassType crossfit = findClassType("CrossFit");
        createActiveMembership(member);

        GroupClass groupClass = new GroupClass();
        groupClass.setTipoClase(crossfit);
        groupClass.setInstructor(instructor);
        groupClass.setFecha(LocalDate.now());
        groupClass.setHoraInicio(LocalTime.of(8, 0));
        groupClass.setSala("Sala D");
        groupClass.setEstado(GroupClassStatus.PROGRAMADA);
        GroupClass savedClass = groupClassRepository.save(groupClass);

        ClassReservation reservation = new ClassReservation();
        reservation.setClaseGrupal(savedClass);
        reservation.setMiembro(member);
        reservation.setFechaReserva(LocalDateTime.now().minusHours(3));
        reservation.setEstado(ClassReservationStatus.RESERVADA);
        ClassReservation savedReservation = classReservationRepository.save(reservation);

        mockMvc.perform(get("/api/instructor/group-classes/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo_clase").value("CrossFit"))
                .andExpect(jsonPath("$[0].cantidad_reservas").value(1));

        AttendanceRequest attendanceRequest = new AttendanceRequest(
                List.of(new AttendanceItemRequest(savedReservation.getId(), ClassReservationStatus.ASISTIO))
        );

        mockMvc.perform(put("/api/instructor/group-classes/{classId}/attendance", savedClass.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(attendanceRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETADA"))
                .andExpect(jsonPath("$.miembros_inscritos[0].estado").value("ASISTIO"));
    }

    private User findMember() {
        return userRepository.findByEmail("miembro@gymxxx.com").orElseThrow();
    }

    private User findInstructor() {
        return userRepository.findByEmail("instructor@gymxxx.com").orElseThrow();
    }

    private ClassType findClassType(String name) {
        return classTypeRepository.findAll().stream()
                .filter(classType -> name.equals(classType.getNombre()))
                .findFirst()
                .orElseThrow();
    }

    private void createActiveMembership(User member) {
        if (!membershipRepository.findByMiembroIdOrderByFechaInicioDesc(member.getId()).isEmpty()) {
            return;
        }

        Membership membership = new Membership();
        membership.setMiembro(member);
        membership.setPlan(membershipPlanRepository.findAll().get(0));
        membership.setFechaInicio(LocalDate.now().minusDays(2));
        membership.setFechaFin(LocalDate.now().plusDays(27));
        membership.setEstado(MembershipStatus.ACTIVA);
        membership.setMetodoPago("EFECTIVO");
        membership.setReferenciaPago("PAGO-CLASE-001");
        membershipRepository.save(membership);

        member.setEstadoMembresia(MembershipStatus.ACTIVA);
        userRepository.save(member);
    }
}
