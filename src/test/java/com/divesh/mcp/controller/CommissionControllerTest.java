package com.divesh.mcp.controller;

import com.divesh.mcp.dto.CommissionResponse;
import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.service.CommissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommissionController.class)
class CommissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommissionService commissionService;

    @Test
    void validRequestReturns200WithCalculatedResponse() throws Exception {
        when(commissionService.calculateCommission(
                anyDouble(), eq(Category.ELECTRONICS), eq(SellerTier.PREMIUM)))
                .thenReturn(new CommissionResponse(
                        1000.0, Category.ELECTRONICS, SellerTier.PREMIUM,
                        6.0, 60.0, 10.8, 70.8));

        mockMvc.perform(post("/api/v1/commission/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderValue": 1000.0, "category": "ELECTRONICS", "sellerTier": "PREMIUM"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFee").value(70.8))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.sellerTier").value("PREMIUM"));
    }

    @Test
    void missingOrderValueReturns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/commission/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "ELECTRONICS", "sellerTier": "PREMIUM"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.orderValue").exists());
    }
}
