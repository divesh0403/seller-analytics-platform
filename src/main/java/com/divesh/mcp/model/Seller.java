package com.divesh.mcp.model;

public class Seller {

    private String sellerId;
    private String sellerName;
    private String status;

    public Seller() {
    }

    public Seller(String sellerId, String sellerName, String status) {
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.status = status;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}