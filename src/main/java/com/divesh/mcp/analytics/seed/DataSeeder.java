package com.divesh.mcp.analytics.seed;

import com.divesh.mcp.analytics.entity.*;
import com.divesh.mcp.analytics.enums.*;
import com.divesh.mcp.analytics.repository.SellerRepository;
import jakarta.persistence.EntityManager;
import net.datafaker.Faker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.IntConsumer;

/**
 * Generates realistic sample data with DataFaker for local/demo databases.
 *
 * <p>Disabled by default; enable with {@code app.seeder.enabled=true}. It is
 * also idempotent — if sellers already exist it does nothing — so it is safe
 * to leave enabled on a dev database. Data is inserted in chunked transactions
 * with JDBC batching so the ~230k rows load in seconds.
 */
@Component
@ConditionalOnProperty(prefix = "app.seeder", name = "enabled", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final int SELLERS = 500;
    private static final int CATEGORIES = 100;      // 10 roots + 90 children
    private static final int ROOT_CATEGORIES = 10;
    private static final int WAREHOUSES = 10;
    private static final int CUSTOMERS = 20_000;
    private static final int PRODUCTS = 5_000;
    private static final int ORDERS = 50_000;
    private static final int ORDER_ITEMS = 150_000;
    private static final int SHIPMENTS = 10_000;
    private static final int REWARDS = 2_000;
    private static final int PAYOUTS = 1_500;
    private static final int RETURNS = 500;
    private static final int AUDIT_LOGS = 200;
    private static final int CHUNK = 2_000;

    private final EntityManager em;
    private final SellerRepository sellerRepository;
    private final TransactionTemplate tx;

    private final Faker faker = new Faker();
    private final Random rnd = new Random(42);

    // Collected identifiers used to wire foreign keys without loading parents.
    private final List<UUID> tierIds = new ArrayList<>();
    private final List<UUID> warehouseIds = new ArrayList<>();
    private final List<UUID> rootCategoryIds = new ArrayList<>();
    private final List<UUID> categoryIds = new ArrayList<>();
    private final List<UUID> sellerIds = new ArrayList<>();
    private final List<UUID> customerIds = new ArrayList<>();
    private final List<UUID> productIds = new ArrayList<>();
    private final Map<UUID, BigDecimal> productPrices = new HashMap<>();
    private final List<UUID> orderIds = new ArrayList<>();
    private final List<UUID> sampleOrderItemIds = new ArrayList<>();

    public DataSeeder(EntityManager em,
                      SellerRepository sellerRepository,
                      PlatformTransactionManager txManager) {
        this.em = em;
        this.sellerRepository = sellerRepository;
        this.tx = new TransactionTemplate(txManager);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (sellerRepository.count() > 0) {
            log.info("Data already present ({} sellers); skipping seeding.", sellerRepository.count());
            return;
        }
        long start = System.currentTimeMillis();
        log.info("Seeding sample data...");

        seedTiers();
        seedWarehouses();
        seedCategoryRoots();
        seedCategoryChildren();
        seedSellers();
        seedSellerAddresses();
        seedSellerPerformance();
        seedCustomers();
        seedProducts();
        seedInventory();
        seedCommissionRules();
        seedOrders();
        seedOrderItems();
        seedShipments();
        seedRewards();
        seedPayouts();
        seedReturns();
        seedAuditLogs();

        log.info("Seeding complete in {} ms.", System.currentTimeMillis() - start);
    }

    // -- generic chunked persister ------------------------------------------
    private void seedInChunks(String label, int total, IntConsumer perRow) {
        for (int s = 0; s < total; s += CHUNK) {
            final int startIdx = s;
            final int endEx = Math.min(s + CHUNK, total);
            tx.executeWithoutResult(status -> {
                for (int i = startIdx; i < endEx; i++) {
                    perRow.accept(i);
                }
                em.flush();
                em.clear();
            });
        }
        log.info("  seeded {} {}", total, label);
    }

    private <T> T ref(Class<T> type, UUID id) {
        return em.getReference(type, id);
    }

    private UUID randomOf(List<UUID> ids) {
        return ids.get(rnd.nextInt(ids.size()));
    }

    private BigDecimal money(double min, double max) {
        return BigDecimal.valueOf(min + rnd.nextDouble() * (max - min))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private <E extends Enum<E>> E randomEnum(E[] values) {
        return values[rnd.nextInt(values.length)];
    }

    // -- phases -------------------------------------------------------------
    private void seedTiers() {
        BigDecimal[] minSales = {BigDecimal.ZERO, BigDecimal.valueOf(50_000),
                BigDecimal.valueOf(250_000), BigDecimal.valueOf(1_000_000)};
        BigDecimal[] discounts = {BigDecimal.ZERO, BigDecimal.valueOf(1.0),
                BigDecimal.valueOf(2.5), BigDecimal.valueOf(5.0)};
        TierLevel[] levels = TierLevel.values();
        tx.executeWithoutResult(status -> {
            for (int i = 0; i < levels.length; i++) {
                SellerTier t = new SellerTier();
                t.setName(levels[i]);
                t.setDescription(levels[i] + " tier");
                t.setMinMonthlySales(minSales[i]);
                t.setCommissionDiscountRate(discounts[i].setScale(2, RoundingMode.HALF_UP));
                em.persist(t);
                tierIds.add(t.getId());
            }
            em.flush();
        });
        log.info("  seeded {} seller tiers", tierIds.size());
    }

    private void seedWarehouses() {
        seedInChunks("warehouses", WAREHOUSES, i -> {
            Warehouse w = new Warehouse();
            w.setCode(String.format("WH-%04d", i + 1));
            w.setName("Warehouse " + (i + 1));
            w.setCity(faker.address().city());
            w.setCountry(faker.address().country());
            w.setCapacity(10_000 + rnd.nextInt(90_000));
            em.persist(w);
            warehouseIds.add(w.getId());
        });
    }

    private void seedCategoryRoots() {
        seedInChunks("root categories", ROOT_CATEGORIES, i -> {
            Category c = new Category();
            c.setName("Category Root " + (i + 1));
            c.setDescription(faker.commerce().department());
            em.persist(c);
            rootCategoryIds.add(c.getId());
            categoryIds.add(c.getId());
        });
    }

    private void seedCategoryChildren() {
        seedInChunks("child categories", CATEGORIES - ROOT_CATEGORIES, i -> {
            Category c = new Category();
            c.setName("Category Sub " + (i + 1));
            c.setDescription(faker.commerce().department());
            c.setParent(ref(Category.class, randomOf(rootCategoryIds)));
            em.persist(c);
            categoryIds.add(c.getId());
        });
    }

    private void seedSellers() {
        SellerStatus[] statuses = SellerStatus.values();
        seedInChunks("sellers", SELLERS, i -> {
            Seller s = new Seller();
            s.setName(faker.company().name());
            s.setEmail("seller" + i + "@example.com");
            s.setPhone(faker.phoneNumber().subscriberNumber(10));
            s.setTier(ref(SellerTier.class, randomOf(tierIds)));
            s.setStatus(randomEnum(statuses));
            em.persist(s);
            sellerIds.add(s.getId());
        });
    }

    private void seedSellerAddresses() {
        AddressType[] types = AddressType.values();
        seedInChunks("seller addresses", SELLERS, i -> {
            SellerAddress a = new SellerAddress();
            a.setSeller(ref(Seller.class, sellerIds.get(i)));
            a.setType(randomEnum(types));
            a.setLine1(faker.address().streetAddress());
            a.setLine2(faker.address().secondaryAddress());
            a.setCity(faker.address().city());
            a.setState(faker.address().state());
            a.setCountry(faker.address().country());
            a.setPostalCode(faker.address().zipCode());
            em.persist(a);
        });
    }

    private void seedSellerPerformance() {
        seedInChunks("seller performance", SELLERS, i -> {
            SellerPerformance p = new SellerPerformance();
            p.setSeller(ref(Seller.class, sellerIds.get(i)));
            p.setPeriodStart(LocalDate.now().minusMonths(1).withDayOfMonth(1));
            p.setPeriodEnd(LocalDate.now().withDayOfMonth(1).minusDays(1));
            p.setTotalSales(money(1_000, 500_000));
            p.setTotalOrders(rnd.nextInt(500));
            p.setCancelledOrders(rnd.nextInt(50));
            p.setReturnRate(money(0, 15));
            p.setAverageRating(BigDecimal.valueOf(1 + rnd.nextDouble() * 4).setScale(2, RoundingMode.HALF_UP));
            em.persist(p);
        });
    }

    private void seedCustomers() {
        CustomerStatus[] statuses = CustomerStatus.values();
        seedInChunks("customers", CUSTOMERS, i -> {
            Customer c = new Customer();
            c.setName(faker.name().fullName());
            c.setEmail("customer" + i + "@example.com");
            c.setPhone(faker.phoneNumber().subscriberNumber(10));
            c.setStatus(randomEnum(statuses));
            em.persist(c);
            customerIds.add(c.getId());
        });
    }

    private void seedProducts() {
        ProductStatus[] statuses = ProductStatus.values();
        seedInChunks("products", PRODUCTS, i -> {
            Product p = new Product();
            p.setName(faker.commerce().productName());
            p.setSku(String.format("SKU-%07d", i + 1));
            p.setDescription(faker.lorem().sentence());
            BigDecimal price = money(5, 2_000);
            p.setPrice(price);
            p.setStatus(randomEnum(statuses));
            p.setSeller(ref(Seller.class, randomOf(sellerIds)));
            p.setCategory(ref(Category.class, randomOf(categoryIds)));
            em.persist(p);
            productIds.add(p.getId());
            productPrices.put(p.getId(), price);
        });
    }

    private void seedInventory() {
        seedInChunks("inventory", PRODUCTS, i -> {
            Inventory inv = new Inventory();
            inv.setProduct(ref(Product.class, productIds.get(i)));
            inv.setWarehouse(ref(Warehouse.class, randomOf(warehouseIds)));
            inv.setQuantityAvailable(rnd.nextInt(1_000));
            inv.setQuantityReserved(rnd.nextInt(100));
            inv.setReorderLevel(10 + rnd.nextInt(50));
            em.persist(inv);
        });
    }

    private void seedCommissionRules() {
        tx.executeWithoutResult(status -> {
            for (UUID tierId : tierIds) {
                CommissionRule r = new CommissionRule();
                r.setTier(ref(SellerTier.class, tierId));
                r.setCategory(null);
                r.setCommissionRate(money(4, 12));
                r.setEffectiveFrom(LocalDate.now());
                r.setEffectiveTo(null);
                r.setActive(true);
                em.persist(r);
            }
            em.flush();
        });
        log.info("  seeded {} commission rules", tierIds.size());
    }

    private void seedOrders() {
        OrderStatus[] orderStatuses = OrderStatus.values();
        PaymentMode[] paymentModes = PaymentMode.values();
        PaymentStatus[] paymentStatuses = PaymentStatus.values();
        seedInChunks("orders", ORDERS, i -> {
            Order o = new Order();
            o.setOrderNumber(String.format("ORD-%08d", i + 1));
            o.setCustomer(ref(Customer.class, randomOf(customerIds)));
            o.setSeller(ref(Seller.class, randomOf(sellerIds)));
            o.setStatus(randomEnum(orderStatuses));
            o.setPaymentMode(randomEnum(paymentModes));
            o.setPaymentStatus(randomEnum(paymentStatuses));
            o.setTotalAmount(money(50, 20_000));
            o.setPlacedAt(Instant.now().minus(rnd.nextInt(365), ChronoUnit.DAYS));
            em.persist(o);
            orderIds.add(o.getId());
        });
    }

    private void seedOrderItems() {
        seedInChunks("order items", ORDER_ITEMS, i -> {
            UUID productId = randomOf(productIds);
            BigDecimal unit = productPrices.get(productId);
            int qty = 1 + rnd.nextInt(5);
            OrderItem it = new OrderItem();
            it.setOrder(ref(Order.class, randomOf(orderIds)));
            it.setProduct(ref(Product.class, productId));
            it.setQuantity(qty);
            it.setUnitPrice(unit);
            it.setLineTotal(unit.multiply(BigDecimal.valueOf(qty)));
            em.persist(it);
            if (sampleOrderItemIds.size() < RETURNS) {
                sampleOrderItemIds.add(it.getId());
            }
        });
    }

    private void seedShipments() {
        ShipmentStatus[] statuses = ShipmentStatus.values();
        seedInChunks("shipments", SHIPMENTS, i -> {
            Shipment sh = new Shipment();
            sh.setOrder(ref(Order.class, orderIds.get(i)));   // one shipment per distinct order
            sh.setWarehouse(ref(Warehouse.class, randomOf(warehouseIds)));
            sh.setTrackingNumber(String.format("TRK-%08d", i + 1));
            sh.setCarrier(faker.company().name());
            sh.setStatus(randomEnum(statuses));
            sh.setShippedAt(Instant.now().minus(rnd.nextInt(30), ChronoUnit.DAYS));
            sh.setDeliveredAt(null);
            em.persist(sh);
        });
    }

    private void seedRewards() {
        RewardType[] types = RewardType.values();
        seedInChunks("seller rewards", REWARDS, i -> {
            SellerReward r = new SellerReward();
            r.setSeller(ref(Seller.class, randomOf(sellerIds)));
            r.setType(randomEnum(types));
            r.setAmount(money(10, 5_000));
            r.setDescription(faker.lorem().sentence());
            r.setAwardedAt(Instant.now().minus(rnd.nextInt(180), ChronoUnit.DAYS));
            em.persist(r);
        });
    }

    private void seedPayouts() {
        PayoutStatus[] statuses = PayoutStatus.values();
        seedInChunks("payouts", PAYOUTS, i -> {
            Payout p = new Payout();
            p.setSeller(ref(Seller.class, randomOf(sellerIds)));
            p.setAmount(money(100, 100_000));
            p.setStatus(randomEnum(statuses));
            p.setPeriodStart(LocalDate.now().minusMonths(1).withDayOfMonth(1));
            p.setPeriodEnd(LocalDate.now().withDayOfMonth(1).minusDays(1));
            p.setProcessedAt(Instant.now().minus(rnd.nextInt(60), ChronoUnit.DAYS));
            em.persist(p);
        });
    }

    private void seedReturns() {
        ReturnReason[] reasons = ReturnReason.values();
        ReturnStatus[] statuses = ReturnStatus.values();
        int total = Math.min(RETURNS, sampleOrderItemIds.size());
        seedInChunks("return requests", total, i -> {
            ReturnRequest r = new ReturnRequest();
            r.setOrderItem(ref(OrderItem.class, sampleOrderItemIds.get(i)));
            r.setReason(randomEnum(reasons));
            r.setStatus(randomEnum(statuses));
            r.setRefundAmount(money(10, 2_000));
            r.setRequestedAt(Instant.now().minus(rnd.nextInt(90), ChronoUnit.DAYS));
            r.setResolvedAt(null);
            em.persist(r);
        });
    }

    private void seedAuditLogs() {
        AuditAction[] actions = AuditAction.values();
        String[] entities = {"Seller", "Product", "Order", "Payout", "Shipment"};
        seedInChunks("audit logs", AUDIT_LOGS, i -> {
            AuditLog a = new AuditLog();
            a.setEntityName(entities[rnd.nextInt(entities.length)]);
            a.setEntityId(randomOf(sellerIds));
            a.setAction(randomEnum(actions));
            a.setPerformedBy(faker.internet().username());
            a.setDetails(faker.lorem().sentence());
            em.persist(a);
        });
    }
}
