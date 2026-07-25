package com.divesh.mcp.analytics.tools;

import com.divesh.mcp.analytics.dto.LabelValueDto;
import com.divesh.mcp.analytics.dto.LowInventoryDto;
import com.divesh.mcp.analytics.dto.SellerPerformanceStatDto;
import com.divesh.mcp.analytics.dto.ShipmentDelayDto;
import com.divesh.mcp.analytics.dto.TrendPointDto;
import com.divesh.mcp.analytics.dto.WarehouseUtilizationDto;
import com.divesh.mcp.analytics.service.AnalyticsService;
import com.divesh.mcp.analytics.sql.SafeAnalyticsQueryService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * MCP tools exposing the 25 analytics queries. Each delegates to
 * {@link AnalyticsService} and returns record DTOs.
 */
@Component
public class AnalyticsTool {

    private final AnalyticsService analyticsService;
    private final SafeAnalyticsQueryService safeAnalyticsQueryService;

    public AnalyticsTool(AnalyticsService analyticsService,
                         SafeAnalyticsQueryService safeAnalyticsQueryService) {
        this.analyticsService = analyticsService;
        this.safeAnalyticsQueryService = safeAnalyticsQueryService;
    }

    @McpTool(name = "runAnalyticsQuery",
            description = "Runs a validated read-only analytics SQL query (SELECT/WITH only; DDL/DML, "
                    + "UNION, comments and multiple statements are rejected) and returns up to 1000 rows")
    public List<Map<String, Object>> runAnalyticsQuery(
            @McpToolParam(description = "Read-only SQL query (must start with SELECT or WITH)") String sql) {
        return safeAnalyticsQueryService.execute(sql);
    }

    @McpTool(name = "topSellers", description = "Top sellers by total order revenue")
    public List<LabelValueDto> topSellers(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.topSellers(limit);
    }

    @McpTool(name = "revenueByState", description = "Total order revenue grouped by seller state")
    public List<LabelValueDto> revenueByState() {
        return analyticsService.revenueByState();
    }

    @McpTool(name = "revenueByCategory", description = "Order-item revenue grouped by product category")
    public List<LabelValueDto> revenueByCategory() {
        return analyticsService.revenueByCategory();
    }

    @McpTool(name = "topBrands", description = "Top brands by order-item revenue")
    public List<LabelValueDto> topBrands(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.topBrands(limit);
    }

    @McpTool(name = "commissionTrend", description = "Monthly total commission trend")
    public List<TrendPointDto> commissionTrend() {
        return analyticsService.commissionTrend();
    }

    @McpTool(name = "rewardTrend", description = "Monthly total seller-reward trend")
    public List<TrendPointDto> rewardTrend() {
        return analyticsService.rewardTrend();
    }

    @McpTool(name = "pendingPayouts", description = "Sellers with the largest pending/processing payouts")
    public List<LabelValueDto> pendingPayouts(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.pendingPayouts(limit);
    }

    @McpTool(name = "shipmentDelays", description = "Shipment delay counts by courier partner")
    public List<ShipmentDelayDto> shipmentDelays() {
        return analyticsService.shipmentDelays();
    }

    @McpTool(name = "warehouseUtilization", description = "Stock used vs capacity per warehouse")
    public List<WarehouseUtilizationDto> warehouseUtilization() {
        return analyticsService.warehouseUtilization();
    }

    @McpTool(name = "lowInventory", description = "Products below an available-stock threshold")
    public List<LowInventoryDto> lowInventory(@McpToolParam(description = "Available-stock threshold") int threshold,
                                              @McpToolParam(description = "Max rows") int limit) {
        return analyticsService.lowInventory(threshold, limit);
    }

    @McpTool(name = "ordersByStatus", description = "Order count and revenue grouped by status")
    public List<LabelValueDto> ordersByStatus() {
        return analyticsService.ordersByStatus();
    }

    @McpTool(name = "revenueByPaymentMode", description = "Order revenue grouped by payment mode")
    public List<LabelValueDto> revenueByPaymentMode() {
        return analyticsService.revenueByPaymentMode();
    }

    @McpTool(name = "sellersByTier", description = "Seller count grouped by tier")
    public List<LabelValueDto> sellersByTier() {
        return analyticsService.sellersByTier();
    }

    @McpTool(name = "avgOrderValueBySeller", description = "Average order value per seller (top by AOV)")
    public List<LabelValueDto> avgOrderValueBySeller(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.avgOrderValueBySeller(limit);
    }

    @McpTool(name = "topProductsByUnits", description = "Top products by units sold")
    public List<LabelValueDto> topProductsByUnits(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.topProductsByUnits(limit);
    }

    @McpTool(name = "returnsByCategory", description = "Return-request count grouped by product category")
    public List<LabelValueDto> returnsByCategory() {
        return analyticsService.returnsByCategory();
    }

    @McpTool(name = "refundsByStatus", description = "Refund amount and count grouped by status")
    public List<LabelValueDto> refundsByStatus() {
        return analyticsService.refundsByStatus();
    }

    @McpTool(name = "gstByMonth", description = "Monthly GST collected from invoices")
    public List<TrendPointDto> gstByMonth() {
        return analyticsService.gstByMonth();
    }

    @McpTool(name = "settlementsByStatus", description = "Settlement net amount grouped by status")
    public List<LabelValueDto> settlementsByStatus() {
        return analyticsService.settlementsByStatus();
    }

    @McpTool(name = "topCustomers", description = "Top customers by total spend")
    public List<LabelValueDto> topCustomers(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.topCustomers(limit);
    }

    @McpTool(name = "inventoryValueByWarehouse", description = "Inventory value (stock x selling price) per warehouse")
    public List<LabelValueDto> inventoryValueByWarehouse() {
        return analyticsService.inventoryValueByWarehouse();
    }

    @McpTool(name = "topSellerPerformance", description = "Top sellers by recorded performance sales")
    public List<SellerPerformanceStatDto> topSellerPerformance(@McpToolParam(description = "Max rows") int limit) {
        return analyticsService.topSellerPerformance(limit);
    }

    @McpTool(name = "productsByStatus", description = "Product count grouped by status")
    public List<LabelValueDto> productsByStatus() {
        return analyticsService.productsByStatus();
    }

    @McpTool(name = "rewardsByCampaign", description = "Reward amount and count grouped by campaign")
    public List<LabelValueDto> rewardsByCampaign() {
        return analyticsService.rewardsByCampaign();
    }

    @McpTool(name = "orderRevenueTrend", description = "Monthly order revenue and count trend")
    public List<TrendPointDto> orderRevenueTrend() {
        return analyticsService.orderRevenueTrend();
    }
}
