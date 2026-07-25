package com.divesh.mcp.service;

import com.divesh.mcp.model.Seller;
import org.springframework.stereotype.Service;

@Service
public class SellerService {

    public Seller getSellerDetails(String sellerId) {

        return new Seller(
                sellerId,
                "ABC Traders",
                "ACTIVE"
        );
    }
}