package com.mineops;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MineOpsIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private String loginAndGetToken(String email) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"MineOps@1234\"}";
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.get("data").get("accessToken").asText();
    }

    @Test
    void verifiesSeededAnalyticsRbacSiteIsolationAndBusinessRules() throws Exception {
        String adminToken = loginAndGetToken("superadmin@mineops.demo");
        String staffToken = loginAndGetToken("staff@mineops.demo");
        String invToken = loginAndGetToken("inventory@mineops.demo");

        // 1. Seeded dashboard counts
        MvcResult dashRes = mockMvc.perform(get("/api/v1/reports/dashboard")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode kpis = objectMapper.readTree(dashRes.getResponse().getContentAsString()).get("data").get("kpis");
        assertThat(kpis.get("totalMiningSites").asInt()).isEqualTo(3);
        assertThat(kpis.get("totalEmployees").asInt()).isEqualTo(50);
        assertThat(kpis.get("totalEquipment").asInt()).isEqualTo(30);

        // 2. RBAC & site isolation enforcement
        mockMvc.perform(get("/api/v1/users").header("Authorization", "Bearer " + staffToken))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/audit-logs").header("Authorization", "Bearer " + staffToken))
            .andExpect(status().isForbidden());

        // Site staff assigned to site 1 cannot post production on site 2
        String crossSiteProd = "{\"miningSiteId\":2,\"mineralId\":1,\"productionDate\":\"2026-12-11\",\"shiftName\":\"MORNING\",\"plannedQuantity\":100,\"actualQuantity\":95}";
        mockMvc.perform(post("/api/v1/production")
                .header("Authorization", "Bearer " + staffToken)
                .contentType(MediaType.APPLICATION_JSON).content(crossSiteProd))
            .andExpect(status().isForbidden());

        // 3. Duplicate material SKU blocked with 409 Conflict
        String dupSku = "{\"sku\":\"MAT-0001\",\"name\":\"Dup Valve\",\"categoryId\":1,\"unitOfMeasure\":\"Units\",\"unitCost\":50.00,\"reorderLevel\":5}";
        mockMvc.perform(post("/api/v1/inventory/materials")
                .header("Authorization", "Bearer " + invToken)
                .contentType(MediaType.APPLICATION_JSON).content(dupSku))
            .andExpect(status().isConflict());

        // 4. Negative stock prevented with 400 Bad Request
        String negStock = "{\"warehouseId\":1,\"materialId\":1,\"movementType\":\"ISSUE\",\"quantityDelta\":-999999,\"notes\":\"Exceeds available\"}";
        mockMvc.perform(post("/api/v1/inventory/adjust")
                .header("Authorization", "Bearer " + invToken)
                .contentType(MediaType.APPLICATION_JSON).content(negStock))
            .andExpect(status().isBadRequest());

        // 5. End-to-end Procurement: create PR -> approve PR -> create PO -> approve PO -> partial GRN
        String prBody = "{\"miningSiteId\":1,\"justification\":\"Emergency drill bit stock\",\"items\":[{\"materialId\":1,\"quantity\":10}]}";
        MvcResult prRes = mockMvc.perform(post("/api/v1/procurement/requests")
                .header("Authorization", "Bearer " + invToken)
                .contentType(MediaType.APPLICATION_JSON).content(prBody))
            .andExpect(status().isCreated())
            .andReturn();
        long prId = objectMapper.readTree(prRes.getResponse().getContentAsString()).get("data").get("id").asLong();

        mockMvc.perform(patch("/api/v1/procurement/requests/" + prId + "/status?status=APPROVED")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk());

        String poBody = "{\"purchaseRequestId\":" + prId + ",\"supplierId\":1,\"warehouseId\":1,\"items\":[{\"materialId\":1,\"quantity\":10}]}";
        MvcResult poRes = mockMvc.perform(post("/api/v1/procurement/orders")
                .header("Authorization", "Bearer " + invToken)
                .contentType(MediaType.APPLICATION_JSON).content(poBody))
            .andExpect(status().isCreated())
            .andReturn();
        long poId = objectMapper.readTree(poRes.getResponse().getContentAsString()).get("data").get("id").asLong();

        mockMvc.perform(patch("/api/v1/procurement/orders/" + poId + "/status?status=APPROVED")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk());

        String grnBody = "{\"items\":[{\"materialId\":1,\"receivedQty\":4}],\"notes\":\"Partial batch 1\"}";
        MvcResult grnRes = mockMvc.perform(post("/api/v1/procurement/orders/" + poId + "/receive")
                .header("Authorization", "Bearer " + invToken)
                .contentType(MediaType.APPLICATION_JSON).content(grnBody))
            .andExpect(status().isCreated())
            .andReturn();
        assertThat(objectMapper.readTree(grnRes.getResponse().getContentAsString()).get("data").get("receivedQtyTotal").asInt()).isEqualTo(4);
    }
}
