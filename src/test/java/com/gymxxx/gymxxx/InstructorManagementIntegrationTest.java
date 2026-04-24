package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.instructor.InstructorRequest;
import com.gymxxx.gymxxx.model.ClassType;
import com.gymxxx.gymxxx.repository.ClassTypeRepository;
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
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InstructorManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClassTypeRepository classTypeRepository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCrudShouldCreateListUpdateAndDeactivateInstructor() throws Exception {
        ClassType crossfit = findClassType("CrossFit");
        ClassType yoga = findClassType("Yoga");

        InstructorRequest createRequest = new InstructorRequest(
                "Sara",
                "Lopez",
                "INST-777",
                "sara.lopez@gymxxx.com",
                "3015555555",
                LocalDate.of(1991, 6, 10),
                "Contacto Sara",
                List.of(crossfit.getId(), yoga.getId())
        );

        MvcResult createResult = mockMvc.perform(post("/api/admin/instructors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("sara.lopez@gymxxx.com"))
                .andExpect(jsonPath("$.password_temporal").value("Instructor123*"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long instructorId = created.get("id").asLong();

        mockMvc.perform(get("/api/admin/instructors")
                        .param("especialidad_id", crossfit.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].email").isArray());

        InstructorRequest updateRequest = new InstructorRequest(
                "Sara",
                "Lopez Diaz",
                "INST-777",
                "sara.actualizada@gymxxx.com",
                "3015555556",
                LocalDate.of(1991, 6, 10),
                "Contacto Sara",
                List.of(yoga.getId())
        );

        mockMvc.perform(put("/api/admin/instructors/{instructorId}", instructorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apellido").value("Lopez Diaz"))
                .andExpect(jsonPath("$.especialidades[0]").value("Yoga"));

        mockMvc.perform(delete("/api/admin/instructors/{instructorId}", instructorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    private ClassType findClassType(String name) {
        return classTypeRepository.findAll().stream()
                .filter(type -> name.equals(type.getNombre()))
                .findFirst()
                .orElseThrow();
    }
}
