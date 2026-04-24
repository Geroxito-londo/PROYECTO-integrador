package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.classtype.ClassTypeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClassTypeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCrudShouldCreateUpdateListAndDeactivateClassType() throws Exception {
        ClassTypeRequest createRequest = new ClassTypeRequest(
                "Pilates",
                "Clase enfocada en control postural.",
                50,
                16,
                true
        );

        MvcResult createResult = mockMvc.perform(post("/api/admin/class-types")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Pilates"))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long classTypeId = createdNode.get("id").asLong();

        mockMvc.perform(get("/api/admin/class-types"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nombre").isArray());

        ClassTypeRequest updateRequest = new ClassTypeRequest(
                "Pilates Pro",
                "Clase enfocada en control postural y fuerza.",
                55,
                18,
                true
        );

        mockMvc.perform(put("/api/admin/class-types/{classTypeId}", classTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Pilates Pro"));

        mockMvc.perform(delete("/api/admin/class-types/{classTypeId}", classTypeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }
}
