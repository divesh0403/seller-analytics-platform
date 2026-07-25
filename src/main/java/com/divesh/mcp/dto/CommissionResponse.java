package com.divesh.mcp.dto;
import com.divesh.mcp.enums.Category;
import com.divesh.mcp.enums.SellerTier;

public class CommissionResponse {

    private double orderValue;
    private double commissionRate;
    private double commission;
    private double gst;
    private double totalFee;
    private Category category;
    private SellerTier sellerTier;

    public CommissionResponse() {
    }

    public CommissionResponse(double orderValue,
                              Category category,
                              SellerTier sellerTier,
                              double commissionRate,
                              double commission,
                              double gst,
                              double totalFee) {
        this.orderValue = orderValue;
        this.category = category;
        this.sellerTier = sellerTier;
        this.commissionRate = commissionRate;
        this.commission = commission;
        this.gst = gst;
        this.totalFee = totalFee;
    }

    public double getOrderValue() {
        return orderValue;
    }

    public void setOrderValue(double orderValue) {
        this.orderValue = orderValue;
    }

    public double getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(double commissionRate) {
        this.commissionRate = commissionRate;
    }

    public double getCommission() {
        return commission;
    }

    public void setCommission(double commission) {
        this.commission = commission;
    }

    public double getGst() {
        return gst;
    }

    public void setGst(double gst) {
        this.gst = gst;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(double totalFee) {
        this.totalFee = totalFee;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public SellerTier getSellerTier() {
        return sellerTier;
    }

    public void setSellerTier(SellerTier sellerTier) {
        this.sellerTier = sellerTier;
    }
}