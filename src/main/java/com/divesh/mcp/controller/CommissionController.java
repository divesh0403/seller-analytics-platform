package com.divesh.mcp.controller;

import com.divesh.mcp.request.CommissionRequest;
import com.divesh.mcp.dto.CommissionResponse;
import com.divesh.mcp.service.CommissionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/commission")
public class CommissionController {

    private final CommissionService commissionService;

    public CommissionController(CommissionService commissionService) {
        this.commissionService = commissionService;
    }

    @PostMapping("/calculate")
    public CommissionResponse calculateCommission(
            @Valid @RequestBody CommissionRequest request){

        return commissionService.calculateCommission(
                request.getOrderValue(),
                request.getCategory(),
                request.getSellerTier()
        );
    }
}