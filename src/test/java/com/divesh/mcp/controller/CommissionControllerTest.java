package com.divesh.mcp.controller;

import com.divesh.mcp.dto.CommissionResponse;
import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;
import com.divesh.mcp.exception.CommissionRuleNotFoundException;
import com.divesh.mcp.exception.InvalidCommissionInputException;
import com.divesh.mcp.security.JwtService;
import com.divesh.mcp.service.CommissionService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommissionController.class)
@WithMockUser(roles = "ADMIN")
class CommissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommissionService commissionService;

    // The JwtAuthenticationFilter is a Filter bean included in the @WebMvcTest
    // slice; mock its collaborators so the slice context builds. Auth for these
    // tests comes from @WithMockUser, not from a token.
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void validRequestReturns200WithCalculatedResponse() throws Exception {
        when(commissionService.calculateCommission(
                anyDouble(), eq(Category.ELECTRONICS), eq(SellerTier.PREMIUM)))
                .thenReturn(new CommissionResponse(
                        1000.0, Category.ELECTRONICS, SellerTier.PREMIUM,
                        6.0, 60.0, 10.8, 70.8));

        mockMvc.perform(post("/api/v1/commission/calculate")
                        .with(csrf())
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
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "ELECTRONICS", "sellerTier": "PREMIUM"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.orderValue").exists());
    }

    @Test
    void missingRuleReturns404ProblemDetail() throws Exception {
        when(commissionService.calculateCommission(anyDouble(), any(), any()))
                .thenThrow(new CommissionRuleNotFoundException(Category.ELECTRONICS, SellerTier.PREMIUM));

        mockMvc.perform(post("/api/v1/commission/calculate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderValue": 1000.0, "category": "ELECTRONICS", "sellerTier": "PREMIUM"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Commission rule not found"))
                .andExpect(jsonPath("$.code").value("COMMISSION_RULE_NOT_FOUND"));
    }

    @Test
    void invalidBusinessInputReturns422ProblemDetail() throws Exception {
        when(commissionService.calculateCommission(anyDouble(), any(), any()))
                .thenThrow(new InvalidCommissionInputException("Order value must be greater than zero"));

        mockMvc.perform(post("/api/v1/commission/calculate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderValue": 1000.0, "category": "ELECTRONICS", "sellerTier": "PREMIUM"}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Invalid commission input"))
                .andExpect(jsonPath("$.code").value("INVALID_COMMISSION_INPUT"));
    }
}
