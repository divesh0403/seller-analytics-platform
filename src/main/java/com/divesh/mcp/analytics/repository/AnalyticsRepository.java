package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Order;
import com.divesh.mcp.analytics.repository.projection.LabelValueView;
import com.divesh.mcp.analytics.repository.projection.LowInventoryView;
import com.divesh.mcp.analytics.repository.projection.SellerPerformanceStatView;
import com.divesh.mcp.analytics.repository.projection.ShipmentDelayView;
import com.divesh.mcp.analytics.repository.projection.TrendPointView;
import com.divesh.mcp.analytics.repository.projection.WarehouseUtilizationView;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Read-only native-SQL analytics. Bound to a managed entity only to satisfy the
 * Spring Data repository contract; every method is an explicit native query
 * returning an interface projection. Grouped/aggregated with indexed columns.
 */
public interface AnalyticsRepository extends Repository<Order, UUID> {

    @Query(nativeQuery = true, value = """
            SELECT s.seller_name AS label, SUM(o.total_amount) AS amount, COUNT(o.id) AS metricCount
            FROM orders o JOIN sellers s ON o.seller_id = s.id
            GROUP BY s.id, s.seller_name ORDER BY amount DESC LIMIT :limit""")
    List<LabelValueView> topSellers(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT s.state AS label, SUM(o.total_amount) AS amount, COUNT(o.id) AS metricCount
            FROM orders o JOIN sellers s ON o.seller_id = s.id
            GROUP BY s.state ORDER BY amount DESC""")
    List<LabelValueView> revenueByState();

    @Query(nativeQuery = true, value = """
            SELECT c.name AS label, SUM(oi.line_total) AS amount, COUNT(oi.id) AS metricCount
            FROM order_items oi JOIN products p ON oi.product_id = p.id
            JOIN categories c ON p.category_id = c.id
            GROUP BY c.id, c.name ORDER BY amount DESC""")
    List<LabelValueView> revenueByCategory();

    @Query(nativeQuery = true, value = """
            SELECT b.name AS label, SUM(oi.line_total) AS amount, COUNT(oi.id) AS metricCount
            FROM order_items oi JOIN products p ON oi.product_id = p.id
            JOIN brands b ON p.brand_id = b.id
            GROUP BY b.id, b.name ORDER BY amount DESC LIMIT :limit""")
    List<LabelValueView> topBrands(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT DATE_FORMAT(o.placed_at, '%Y-%m') AS period, SUM(o.commission) AS amount,
                   COUNT(o.id) AS metricCount
            FROM orders o WHERE o.placed_at IS NOT NULL GROUP BY period ORDER BY period""")
    List<TrendPointView> commissionTrend();

    @Query(nativeQuery = true, value = """
            SELECT DATE_FORMAT(sr.awarded_at, '%Y-%m') AS period, SUM(sr.amount) AS amount,
                   COUNT(sr.id) AS metricCount
            FROM seller_rewards sr WHERE sr.awarded_at IS NOT NULL GROUP BY period ORDER BY period""")
    List<TrendPointView> rewardTrend();

    @Query(nativeQuery = true, value = """
            SELECT s.seller_name AS label, SUM(p.amount) AS amount, COUNT(p.id) AS metricCount
            FROM payouts p JOIN sellers s ON p.seller_id = s.id
            WHERE p.status IN ('PENDING', 'PROCESSING')
            GROUP BY s.id, s.seller_name ORDER BY amount DESC LIMIT :limit""")
    List<LabelValueView> pendingPayouts(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT cp.name AS courier, COUNT(*) AS totalShipments,
                   SUM(CASE WHEN COALESCE(sh.delivered_at, NOW()) > sh.estimated_delivery_date
                            THEN 1 ELSE 0 END) AS delayedShipments
            FROM shipments sh JOIN courier_partners cp ON sh.courier_id = cp.id
            WHERE sh.estimated_delivery_date IS NOT NULL
            GROUP BY cp.id, cp.name ORDER BY delayedShipments DESC""")
    List<ShipmentDelayView> shipmentDelays();

    @Query(nativeQuery = true, value = """
            SELECT w.code AS warehouseCode, w.name AS warehouseName, w.capacity AS capacity,
                   COALESCE(SUM(i.stock), 0) AS usedStock,
                   ROUND(COALESCE(SUM(i.stock), 0) / NULLIF(w.capacity, 0) * 100, 2) AS utilizationPct
            FROM warehouses w LEFT JOIN inventory i ON i.warehouse_id = w.id
            GROUP BY w.id, w.code, w.name, w.capacity ORDER BY utilizationPct DESC""")
    List<WarehouseUtilizationView> warehouseUtilization();

    @Query(nativeQuery = true, value = """
            SELECT p.sku AS sku, p.name AS productName, w.code AS warehouseCode,
                   i.available_stock AS availableStock
            FROM inventory i JOIN products p ON i.product_id = p.id
            JOIN warehouses w ON i.warehouse_id = w.id
            WHERE i.available_stock < :threshold ORDER BY i.available_stock ASC LIMIT :limit""")
    List<LowInventoryView> lowInventory(@Param("threshold") int threshold, @Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT o.status AS label, SUM(o.total_amount) AS amount, COUNT(*) AS metricCount
            FROM orders o GROUP BY o.status ORDER BY metricCount DESC""")
    List<LabelValueView> ordersByStatus();

    @Query(nativeQuery = true, value = """
            SELECT o.payment_mode AS label, SUM(o.total_amount) AS amount, COUNT(*) AS metricCount
            FROM orders o GROUP BY o.payment_mode ORDER BY amount DESC""")
    List<LabelValueView> revenueByPaymentMode();

    @Query(nativeQuery = true, value = """
            SELECT st.name AS label, NULL AS amount, COUNT(s.id) AS metricCount
            FROM sellers s JOIN seller_tiers st ON s.tier_id = st.id
            GROUP BY st.id, st.name ORDER BY metricCount DESC""")
    List<LabelValueView> sellersByTier();

    @Query(nativeQuery = true, value = """
            SELECT s.seller_name AS label, AVG(o.total_amount) AS amount, COUNT(o.id) AS metricCount
            FROM orders o JOIN sellers s ON o.seller_id = s.id
            GROUP BY s.id, s.seller_name ORDER BY amount DESC LIMIT :limit""")
    List<LabelValueView> avgOrderValueBySeller(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT p.name AS label, SUM(oi.line_total) AS amount, SUM(oi.quantity) AS metricCount
            FROM order_items oi JOIN products p ON oi.product_id = p.id
            GROUP BY p.id, p.name ORDER BY metricCount DESC LIMIT :limit""")
    List<LabelValueView> topProductsByUnits(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT c.name AS label, NULL AS amount, COUNT(DISTINCT rr.id) AS metricCount
            FROM return_requests rr JOIN order_items oi ON rr.order_item_id = oi.id
            JOIN products p ON oi.product_id = p.id JOIN categories c ON p.category_id = c.id
            GROUP BY c.id, c.name ORDER BY metricCount DESC""")
    List<LabelValueView> returnsByCategory();

    @Query(nativeQuery = true, value = """
            SELECT rf.status AS label, SUM(rf.amount) AS amount, COUNT(*) AS metricCount
            FROM refunds rf GROUP BY rf.status ORDER BY amount DESC""")
    List<LabelValueView> refundsByStatus();

    @Query(nativeQuery = true, value = """
            SELECT DATE_FORMAT(inv.invoice_date, '%Y-%m') AS period, SUM(inv.gst) AS amount,
                   COUNT(*) AS metricCount
            FROM invoices inv GROUP BY period ORDER BY period""")
    List<TrendPointView> gstByMonth();

    @Query(nativeQuery = true, value = """
            SELECT s.status AS label, SUM(s.net_amount) AS amount, COUNT(*) AS metricCount
            FROM settlements s GROUP BY s.status ORDER BY amount DESC""")
    List<LabelValueView> settlementsByStatus();

    @Query(nativeQuery = true, value = """
            SELECT cu.name AS label, SUM(o.total_amount) AS amount, COUNT(o.id) AS metricCount
            FROM orders o JOIN customers cu ON o.customer_id = cu.id
            GROUP BY cu.id, cu.name ORDER BY amount DESC LIMIT :limit""")
    List<LabelValueView> topCustomers(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT w.name AS label, SUM(i.stock * p.selling_price) AS amount, COUNT(i.id) AS metricCount
            FROM inventory i JOIN products p ON i.product_id = p.id
            JOIN warehouses w ON i.warehouse_id = w.id
            GROUP BY w.id, w.name ORDER BY amount DESC""")
    List<LabelValueView> inventoryValueByWarehouse();

    @Query(nativeQuery = true, value = """
            SELECT s.seller_name AS sellerName, sp.total_sales AS totalSales,
                   sp.total_orders AS totalOrders, sp.average_rating AS averageRating,
                   sp.return_rate AS returnRate
            FROM seller_performance sp JOIN sellers s ON sp.seller_id = s.id
            ORDER BY sp.total_sales DESC LIMIT :limit""")
    List<SellerPerformanceStatView> topSellerPerformance(@Param("limit") int limit);

    @Query(nativeQuery = true, value = """
            SELECT p.status AS label, NULL AS amount, COUNT(*) AS metricCount
            FROM products p GROUP BY p.status ORDER BY metricCount DESC""")
    List<LabelValueView> productsByStatus();

    @Query(nativeQuery = true, value = """
            SELECT sr.campaign AS label, SUM(sr.amount) AS amount, COUNT(*) AS metricCount
            FROM seller_rewards sr WHERE sr.campaign IS NOT NULL
            GROUP BY sr.campaign ORDER BY amount DESC""")
    List<LabelValueView> rewardsByCampaign();

    @Query(nativeQuery = true, value = """
            SELECT DATE_FORMAT(o.placed_at, '%Y-%m') AS period, SUM(o.total_amount) AS amount,
                   COUNT(*) AS metricCount
            FROM orders o WHERE o.placed_at IS NOT NULL GROUP BY period ORDER BY period""")
    List<TrendPointView> orderRevenueTrend();
}
