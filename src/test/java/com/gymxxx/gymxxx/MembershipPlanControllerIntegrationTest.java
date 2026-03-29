package com.gymxxx.gymxxx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gymxxx.gymxxx.dto.plan.MembershipPlanRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MembershipPlanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicPlansShouldReturnSeededPlansSortedByPrice() throws Exception {
        mockMvc.perform(get("/api/public/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Plan Basico"))
                .andExpect(jsonPath("$[1].nombre").value("Plan Plus"))
                .andExpect(jsonPath("$[2].nombre").value("Plan Elite"))
                .andExpect(jsonPath("$[0].precio").value(59.90))
                .andExpect(jsonPath("$[1].precio").value(89.90))
                .andExpect(jsonPath("$[2].precio").value(129.90));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCrudShouldCreateUpdateAndDeactivatePlan() throws Exception {
        MembershipPlanRequest createRequest = new MembershipPlanRequest(
                "Plan Corporativo",
                "Plan de prueba para empresas.",
                45,
                new BigDecimal("149.90"),
                20,
                true
        );

        MvcResult createResult = mockMvc.perform(post("/api/admin/plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Plan Corporativo"))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long planId = createdNode.get("id").asLong();

        MembershipPlanRequest updateRequest = new MembershipPlanRequest(
                "Plan Corporativo Plus",
                "Plan de prueba actualizado.",
                60,
                new BigDecimal("169.90"),
                null,
                true
        );

        mockMvc.perform(put("/api/admin/plans/{planId}", planId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Plan Corporativo Plus"))
                .andExpect(jsonPath("$.precio").value(169.90));

        mockMvc.perform(delete("/api/admin/plans/{planId}", planId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }
}
