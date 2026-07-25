package com.divesh.mcp.analytics.service;

import com.divesh.mcp.analytics.dto.LabelValueDto;
import com.divesh.mcp.analytics.dto.LowInventoryDto;
import com.divesh.mcp.analytics.dto.SellerPerformanceStatDto;
import com.divesh.mcp.analytics.dto.ShipmentDelayDto;
import com.divesh.mcp.analytics.dto.TrendPointDto;
import com.divesh.mcp.analytics.dto.WarehouseUtilizationDto;
import com.divesh.mcp.analytics.repository.AnalyticsRepository;
import com.divesh.mcp.analytics.repository.CustomerRepository;
import com.divesh.mcp.analytics.repository.OrderRepository;
import com.divesh.mcp.analytics.repository.PayoutRepository;
import com.divesh.mcp.analytics.repository.ProductRepository;
import com.divesh.mcp.analytics.repository.SellerRepository;
import com.divesh.mcp.analytics.repository.projection.LabelValueView;
import com.divesh.mcp.analytics.repository.projection.LowInventoryView;
import com.divesh.mcp.analytics.repository.projection.SellerPerformanceStatView;
import com.divesh.mcp.analytics.repository.projection.ShipmentDelayView;
import com.divesh.mcp.analytics.repository.projection.TrendPointView;
import com.divesh.mcp.analytics.repository.projection.WarehouseUtilizationView;
import com.divesh.mcp.common.metrics.BusinessMetrics;
import org.slf4j.Logger;
import org.springframework.cache.annotation.Cacheable;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Read-only aggregate metrics across the analytics domain: simple counts plus
 * 25 native-SQL analytics queries mapped to record DTOs.
 */
@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);

    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final PayoutRepository payoutRepository;
    private final AnalyticsRepository analyticsRepository;
    private final BusinessMetrics businessMetrics;

    public AnalyticsService(SellerRepository sellerRepository,
                            ProductRepository productRepository,
                            OrderRepository orderRepository,
                            CustomerRepository customerRepository,
                            PayoutRepository payoutRepository,
                            AnalyticsRepository analyticsRepository,
                            BusinessMetrics businessMetrics) {
        this.sellerRepository = sellerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.payoutRepository = payoutRepository;
        this.analyticsRepository = analyticsRepository;
        this.businessMetrics = businessMetrics;
    }

    // -- simple counts ------------------------------------------------------
    public long totalSellers() {
        return sellerRepository.count();
    }

    public long totalProducts() {
        return productRepository.count();
    }

    public long totalOrders() {
        return orderRepository.count();
    }

    public long totalCustomers() {
        return customerRepository.count();
    }

    public long totalPayouts() {
        return payoutRepository.count();
    }

    @Cacheable(cacheNames = "analyticsResults")
    public Map<String, Long> summary() {
        log.debug("Building analytics summary");
        businessMetrics.analyticsExecuted();
        Map<String, Long> metrics = new LinkedHashMap<>();
        metrics.put("sellers", totalSellers());
        metrics.put("products", totalProducts());
        metrics.put("orders", totalOrders());
        metrics.put("customers", totalCustomers());
        metrics.put("payouts", totalPayouts());
        return metrics;
    }

    // -- 25 analytics queries ----------------------------------------------
    @Cacheable(cacheNames = "topSellers", key = "#limit")
    public List<LabelValueDto> topSellers(int limit) {
        return labels(analyticsRepository.topSellers(limit));
    }

    public List<LabelValueDto> revenueByState() {
        return labels(analyticsRepository.revenueByState());
    }

    public List<LabelValueDto> revenueByCategory() {
        return labels(analyticsRepository.revenueByCategory());
    }

    public List<LabelValueDto> topBrands(int limit) {
        return labels(analyticsRepository.topBrands(limit));
    }

    public List<TrendPointDto> commissionTrend() {
        return trend(analyticsRepository.commissionTrend());
    }

    public List<TrendPointDto> rewardTrend() {
        return trend(analyticsRepository.rewardTrend());
    }

    public List<LabelValueDto> pendingPayouts(int limit) {
        return labels(analyticsRepository.pendingPayouts(limit));
    }

    public List<ShipmentDelayDto> shipmentDelays() {
        businessMetrics.analyticsExecuted();
        return analyticsRepository.shipmentDelays().stream()
                .map(v -> new ShipmentDelayDto(v.getCourier(), v.getTotalShipments(), v.getDelayedShipments()))
                .toList();
    }

    public List<WarehouseUtilizationDto> warehouseUtilization() {
        businessMetrics.analyticsExecuted();
        return analyticsRepository.warehouseUtilization().stream()
                .map(v -> new WarehouseUtilizationDto(v.getWarehouseCode(), v.getWarehouseName(),
                        v.getCapacity(), v.getUsedStock(), v.getUtilizationPct()))
                .toList();
    }

    public List<LowInventoryDto> lowInventory(int threshold, int limit) {
        businessMetrics.analyticsExecuted();
        return analyticsRepository.lowInventory(threshold, limit).stream()
                .map(v -> new LowInventoryDto(v.getSku(), v.getProductName(),
                        v.getWarehouseCode(), v.getAvailableStock()))
                .toList();
    }

    public List<LabelValueDto> ordersByStatus() {
        return labels(analyticsRepository.ordersByStatus());
    }

    public List<LabelValueDto> revenueByPaymentMode() {
        return labels(analyticsRepository.revenueByPaymentMode());
    }

    public List<LabelValueDto> sellersByTier() {
        return labels(analyticsRepository.sellersByTier());
    }

    public List<LabelValueDto> avgOrderValueBySeller(int limit) {
        return labels(analyticsRepository.avgOrderValueBySeller(limit));
    }

    public List<LabelValueDto> topProductsByUnits(int limit) {
        return labels(analyticsRepository.topProductsByUnits(limit));
    }

    public List<LabelValueDto> returnsByCategory() {
        return labels(analyticsRepository.returnsByCategory());
    }

    public List<LabelValueDto> refundsByStatus() {
        return labels(analyticsRepository.refundsByStatus());
    }

    public List<TrendPointDto> gstByMonth() {
        return trend(analyticsRepository.gstByMonth());
    }

    public List<LabelValueDto> settlementsByStatus() {
        return labels(analyticsRepository.settlementsByStatus());
    }

    public List<LabelValueDto> topCustomers(int limit) {
        return labels(analyticsRepository.topCustomers(limit));
    }

    public List<LabelValueDto> inventoryValueByWarehouse() {
        return labels(analyticsRepository.inventoryValueByWarehouse());
    }

    public List<SellerPerformanceStatDto> topSellerPerformance(int limit) {
        businessMetrics.analyticsExecuted();
        return analyticsRepository.topSellerPerformance(limit).stream()
                .map(v -> new SellerPerformanceStatDto(v.getSellerName(), v.getTotalSales(),
                        v.getTotalOrders(), v.getAverageRating(), v.getReturnRate()))
                .toList();
    }

    public List<LabelValueDto> productsByStatus() {
        return labels(analyticsRepository.productsByStatus());
    }

    public List<LabelValueDto> rewardsByCampaign() {
        return labels(analyticsRepository.rewardsByCampaign());
    }

    public List<TrendPointDto> orderRevenueTrend() {
        return trend(analyticsRepository.orderRevenueTrend());
    }

    // -- projection -> DTO mappers -----------------------------------------
    private List<LabelValueDto> labels(List<LabelValueView> views) {
        businessMetrics.analyticsExecuted();
        return views.stream()
                .map(v -> new LabelValueDto(v.getLabel(), v.getAmount(), v.getMetricCount()))
                .toList();
    }

    private List<TrendPointDto> trend(List<TrendPointView> views) {
        businessMetrics.analyticsExecuted();
        return views.stream()
                .map(v -> new TrendPointDto(v.getPeriod(), v.getAmount(), v.getMetricCount()))
                .toList();
    }
}
