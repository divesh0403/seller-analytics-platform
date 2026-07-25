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
    private static final int CATEGORIES = 50;       // 5 roots + 45 children
    private static final int ROOT_CATEGORIES = 5;
    private static final int WAREHOUSES = 100;
    private static final int COURIERS = 8;
    private static final int BRANDS = 200;
    private static final int CUSTOMERS = 10_000;
    private static final int PRODUCTS = 5_000;
    private static final int ORDERS = 50_000;
    private static final int ORDER_ITEMS = 150_000;
    private static final int SHIPMENTS = 10_000;
    private static final int REWARDS = 2_000;
    private static final int PAYOUTS = 1_500;
    private static final int RETURNS = 500;
    private static final int INVOICES = 5_000;
    private static final int SETTLEMENTS = 1_500;
    private static final int NOTIFICATIONS = 5_000;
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
    private final List<UUID> courierIds = new ArrayList<>();
    private final List<UUID> brandIds = new ArrayList<>();
    private final List<UUID> rootCategoryIds = new ArrayList<>();
    private final List<UUID> categoryIds = new ArrayList<>();
    private final List<UUID> sellerIds = new ArrayList<>();
    private final List<UUID> customerIds = new ArrayList<>();
    private final List<UUID> productIds = new ArrayList<>();
    private final Map<UUID, BigDecimal> productPrices = new HashMap<>();
    private final List<UUID> orderIds = new ArrayList<>();
    private final List<UUID> payoutIds = new ArrayList<>();
    private final List<UUID> returnRequestIds = new ArrayList<>();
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
        seedCouriers();
        seedBrands();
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
        seedInvoices();
        seedSettlements();
        seedRefunds();
        seedNotifications();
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

    // --- Indian sample data ------------------------------------------------
    private static final String[] IN_FIRST = {
            "Aarav", "Vivaan", "Aditya", "Arjun", "Reyansh", "Krishna", "Ishaan", "Rohan",
            "Ananya", "Diya", "Aadhya", "Saanvi", "Aarohi", "Anika", "Priya", "Kavya",
            "Rahul", "Amit", "Sneha", "Pooja", "Neha", "Karan", "Vikram", "Deepak"};
    private static final String[] IN_LAST = {
            "Sharma", "Verma", "Gupta", "Iyer", "Reddy", "Nair", "Patel", "Rao",
            "Singh", "Kumar", "Mehta", "Chopra", "Das", "Menon", "Joshi", "Malhotra",
            "Agarwal", "Bose", "Naidu", "Pillai"};
    private static final String[] IN_CITY = {
            "Mumbai", "Delhi", "Bengaluru", "Hyderabad", "Chennai", "Kolkata", "Pune",
            "Ahmedabad", "Jaipur", "Surat", "Lucknow", "Kanpur", "Nagpur", "Indore",
            "Bhopal", "Patna", "Vadodara", "Coimbatore", "Kochi", "Visakhapatnam"};
    private static final String[] IN_STATE = {
            "Maharashtra", "Delhi", "Karnataka", "Telangana", "Tamil Nadu", "West Bengal",
            "Gujarat", "Rajasthan", "Uttar Pradesh", "Madhya Pradesh", "Bihar", "Kerala",
            "Punjab", "Haryana", "Andhra Pradesh"};
    private static final String[] IN_AREA = {
            "MG Road", "Brigade Road", "Linking Road", "Anna Salai", "Jubilee Hills",
            "Koramangala", "Indiranagar", "Bandra West", "Andheri East", "Salt Lake",
            "Banjara Hills", "Vasant Kunj", "Civil Lines", "Gandhi Nagar", "Model Town"};
    private static final String[] IN_BIZ_SUFFIX = {
            "Traders", "Enterprises", "Industries", "Retail", "Exports", "Trading Co",
            "Agencies", "Distributors"};

    private String indianName() {
        return IN_FIRST[rnd.nextInt(IN_FIRST.length)] + " " + IN_LAST[rnd.nextInt(IN_LAST.length)];
    }

    private String indianCompany() {
        return IN_LAST[rnd.nextInt(IN_LAST.length)] + " " + IN_BIZ_SUFFIX[rnd.nextInt(IN_BIZ_SUFFIX.length)];
    }

    private String indianCity() {
        return IN_CITY[rnd.nextInt(IN_CITY.length)];
    }

    private String indianState() {
        return IN_STATE[rnd.nextInt(IN_STATE.length)];
    }

    private String indianStreet() {
        return (1 + rnd.nextInt(400)) + ", " + IN_AREA[rnd.nextInt(IN_AREA.length)];
    }

    private String indianPincode() {
        return String.format("%06d", 110000 + rnd.nextInt(789000));
    }

    private String indianMobile() {
        return (6 + rnd.nextInt(4)) + String.format("%09d", rnd.nextInt(1_000_000_000));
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
            w.setCity(indianCity());
            w.setCountry("India");
            w.setCapacity(10_000 + rnd.nextInt(90_000));
            em.persist(w);
            warehouseIds.add(w.getId());
        });
    }

    private void seedCouriers() {
        seedInChunks("courier partners", COURIERS, i -> {
            CourierPartner c = new CourierPartner();
            c.setCode(String.format("CUR-%03d", i + 1));
            c.setName(indianCompany());
            c.setContactPhone("9" + String.format("%09d", i));
            c.setContactEmail("courier" + i + "@example.com");
            c.setActive(true);
            em.persist(c);
            courierIds.add(c.getId());
        });
    }

    private void seedBrands() {
        seedInChunks("brands", BRANDS, i -> {
            Brand b = new Brand();
            b.setCode(String.format("BRD-%04d", i + 1));
            b.setName(indianCompany());
            b.setDescription(faker.lorem().sentence());
            b.setCountry("India");
            em.persist(b);
            brandIds.add(b.getId());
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
        BusinessType[] businessTypes = BusinessType.values();
        seedInChunks("sellers", SELLERS, i -> {
            Seller s = new Seller();
            s.setSellerCode(String.format("SLR-%06d", i + 1));
            s.setSellerName(indianCompany());
            s.setLegalName(indianCompany() + " Pvt Ltd");
            s.setEmail("seller" + i + "@example.com");
            s.setMobile("9" + String.format("%09d", i));
            String pan = String.format("ABCDE%04dF", i % 10000);
            s.setPanNumber(pan);
            s.setGstNumber("27" + pan + "1Z5");
            s.setBusinessType(businessTypes[rnd.nextInt(businessTypes.length)]);
            s.setOnboardingDate(LocalDate.now().minusDays(rnd.nextInt(2000)));
            s.setStatus(randomEnum(statuses));
            s.setTier(ref(SellerTier.class, randomOf(tierIds)));
            s.setRating(BigDecimal.valueOf(1 + rnd.nextDouble() * 4).setScale(2, RoundingMode.HALF_UP));
            s.setCity(indianCity());
            s.setState(indianState());
            s.setCountry("India");
            s.setWarehousePreference(faker.options().option("NORTH", "SOUTH", "EAST", "WEST", "CENTRAL"));
            s.setKycVerified(rnd.nextBoolean());
            s.setBankVerified(rnd.nextBoolean());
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
            a.setLine1(indianStreet());
            a.setLine2(IN_AREA[rnd.nextInt(IN_AREA.length)]);
            a.setCity(indianCity());
            a.setState(indianState());
            a.setCountry("India");
            a.setPostalCode(indianPincode());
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
        MembershipTier[] memberships = MembershipTier.values();
        seedInChunks("customers", CUSTOMERS, i -> {
            Customer c = new Customer();
            c.setName(indianName());
            c.setEmail("customer" + i + "@example.com");
            c.setPhone(indianMobile());
            c.setStatus(randomEnum(statuses));
            c.setMembership(memberships[rnd.nextInt(memberships.length)]);
            c.setPreferredLanguage(faker.options().option("EN", "HI", "TA", "TE", "BN"));
            c.setWalletBalance(money(0, 10_000));
            c.setCity(indianCity());
            c.setState(indianState());
            c.setCountry("India");
            em.persist(c);
            customerIds.add(c.getId());
        });
    }

    private void seedProducts() {
        ProductStatus[] statuses = ProductStatus.values();
        BigDecimal[] gstRates = {BigDecimal.valueOf(5), BigDecimal.valueOf(12),
                BigDecimal.valueOf(18), BigDecimal.valueOf(28)};
        seedInChunks("products", PRODUCTS, i -> {
            Product p = new Product();
            p.setName(faker.commerce().productName());
            p.setSku(String.format("SKU-%07d", i + 1));
            p.setUpc(faker.number().digits(12));
            p.setEan(faker.number().digits(13));
            p.setDescription(faker.lorem().sentence());
            p.setDimensions(new Dimensions(
                    BigDecimal.valueOf(1 + rnd.nextInt(200)),
                    BigDecimal.valueOf(1 + rnd.nextInt(150)),
                    BigDecimal.valueOf(1 + rnd.nextInt(100))));
            p.setWeight(money(0.1, 50));
            p.setHsn(faker.number().digits(8));
            p.setGst(gstRates[rnd.nextInt(gstRates.length)]);
            BigDecimal mrp = money(50, 5_000);
            BigDecimal selling = mrp.multiply(BigDecimal.valueOf(0.70 + rnd.nextDouble() * 0.25))
                    .setScale(2, RoundingMode.HALF_UP);
            p.setMrp(mrp);
            p.setSellingPrice(selling);
            p.setStatus(randomEnum(statuses));
            p.setSeller(ref(Seller.class, randomOf(sellerIds)));
            p.setCategory(ref(Category.class, randomOf(categoryIds)));
            p.setSubCategory(ref(Category.class, randomOf(categoryIds)));
            p.setBrand(ref(Brand.class, randomOf(brandIds)));
            em.persist(p);
            productIds.add(p.getId());
            productPrices.put(p.getId(), selling);
        });
    }

    private void seedInventory() {
        seedInChunks("inventory", PRODUCTS, i -> {
            Inventory inv = new Inventory();
            inv.setProduct(ref(Product.class, productIds.get(i)));
            inv.setWarehouse(ref(Warehouse.class, randomOf(warehouseIds)));
            int stock = rnd.nextInt(1_000);
            int reserved = stock == 0 ? 0 : rnd.nextInt(Math.min(stock, 100));
            inv.setStock(stock);
            inv.setReservedStock(reserved);
            inv.setAvailableStock(stock - reserved);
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
            if (i < SHIPMENTS) {
                o.setShipmentNumber(String.format("TRK-%08d", i + 1));
            }
            o.setCustomer(ref(Customer.class, randomOf(customerIds)));
            o.setSeller(ref(Seller.class, randomOf(sellerIds)));
            o.setStatus(randomEnum(orderStatuses));
            o.setPaymentMode(randomEnum(paymentModes));
            o.setPaymentStatus(randomEnum(paymentStatuses));
            BigDecimal orderValue = money(50, 20_000);
            BigDecimal discount = orderValue
                    .multiply(BigDecimal.valueOf(rnd.nextDouble() * 0.2))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal shipping = money(0, 200);
            BigDecimal tax = money(0, 2_000);
            o.setOrderValue(orderValue);
            o.setDiscount(discount);
            o.setCoupon(rnd.nextBoolean() ? "CPN" + rnd.nextInt(10_000) : null);
            o.setShippingCharge(shipping);
            o.setTax(tax);
            o.setCommission(money(0, 1_000));
            o.setReward(money(0, 500));
            o.setTotalAmount(orderValue.subtract(discount).add(shipping).add(tax));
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
            sh.setCourier(ref(CourierPartner.class, randomOf(courierIds)));
            sh.setShipmentNumber(String.format("SHP-%08d", i + 1));
            sh.setTrackingNumber(String.format("TRK-%08d", i + 1));
            sh.setCarrier(indianCompany());
            sh.setStatus(randomEnum(statuses));
            sh.setDimensions(new Dimensions(
                    BigDecimal.valueOf(1 + rnd.nextInt(100)),
                    BigDecimal.valueOf(1 + rnd.nextInt(80)),
                    BigDecimal.valueOf(1 + rnd.nextInt(60))));
            sh.setWeight(money(0.1, 30));
            sh.setShippedAt(Instant.now().minus(rnd.nextInt(30), ChronoUnit.DAYS));
            sh.setDeliveredAt(null);
            sh.setEstimatedDeliveryDate(LocalDate.now().plusDays(1 + rnd.nextInt(7)));
            sh.setDeliveryDate(LocalDate.now().plusDays(2 + rnd.nextInt(5)));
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
            r.setRewardPercentage(money(1, 10));
            r.setCampaign(faker.options().option("DIWALI", "SUMMER", "NEW_YEAR", "FLASH", "LOYALTY"));
            r.setEffectiveFrom(LocalDate.now().minusDays(rnd.nextInt(90)));
            r.setEffectiveTo(LocalDate.now().plusDays(rnd.nextInt(90)));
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
            payoutIds.add(p.getId());
        });
    }

    private void seedInvoices() {
        InvoiceStatus[] statuses = InvoiceStatus.values();
        seedInChunks("invoices", INVOICES, i -> {
            Invoice inv = new Invoice();
            inv.setInvoiceNumber(String.format("INV-%08d", i + 1));
            inv.setSeller(ref(Seller.class, randomOf(sellerIds)));
            inv.setOrder(ref(Order.class, randomOf(orderIds)));
            BigDecimal gross = money(100, 50_000);
            BigDecimal gst = gross.multiply(BigDecimal.valueOf(0.18)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal cgst = gst.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            BigDecimal tds = gross.multiply(BigDecimal.valueOf(0.01)).setScale(2, RoundingMode.HALF_UP);
            inv.setGrossAmount(gross);
            inv.setGst(gst);
            inv.setCgst(cgst);
            inv.setSgst(gst.subtract(cgst));
            inv.setIgst(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            inv.setTds(tds);
            inv.setNetAmount(gross.add(gst).subtract(tds));
            inv.setStatus(randomEnum(statuses));
            inv.setInvoiceDate(LocalDate.now().minusDays(rnd.nextInt(365)));
            em.persist(inv);
        });
    }

    private void seedSettlements() {
        SettlementStatus[] statuses = SettlementStatus.values();
        seedInChunks("settlements", SETTLEMENTS, i -> {
            Settlement s = new Settlement();
            s.setSettlementNumber(String.format("STL-%08d", i + 1));
            s.setSeller(ref(Seller.class, randomOf(sellerIds)));
            if (!payoutIds.isEmpty()) {
                s.setPayout(ref(Payout.class, randomOf(payoutIds)));
            }
            BigDecimal gross = money(1_000, 200_000);
            s.setGrossAmount(gross);
            s.setNetAmount(gross.multiply(BigDecimal.valueOf(0.97)).setScale(2, RoundingMode.HALF_UP));
            s.setStatus(randomEnum(statuses));
            s.setSettlementDate(LocalDate.now().minusDays(rnd.nextInt(180)));
            em.persist(s);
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
            r.setCreatedBy(indianName());
            r.setUpdatedBy(indianName());
            em.persist(r);
            returnRequestIds.add(r.getId());
        });
    }

    private void seedRefunds() {
        RefundStatus[] statuses = RefundStatus.values();
        seedInChunks("refunds", returnRequestIds.size(), i -> {
            Refund rf = new Refund();
            rf.setReturnRequest(ref(ReturnRequest.class, returnRequestIds.get(i)));
            rf.setOrder(ref(Order.class, randomOf(orderIds)));
            rf.setAmount(money(10, 2_000));
            rf.setReason(faker.lorem().sentence());
            rf.setStatus(randomEnum(statuses));
            rf.setCreatedBy(indianName());
            rf.setUpdatedBy(indianName());
            rf.setProcessedAt(Instant.now().minus(rnd.nextInt(30), ChronoUnit.DAYS));
            em.persist(rf);
        });
    }

    private void seedNotifications() {
        NotificationChannel[] channels = NotificationChannel.values();
        Priority[] priorities = Priority.values();
        NotificationStatus[] statuses = NotificationStatus.values();
        seedInChunks("notifications", NOTIFICATIONS, i -> {
            Notification n = new Notification();
            n.setSeller(ref(Seller.class, randomOf(sellerIds)));
            n.setRecipient("user" + i + "@example.com");
            n.setChannel(randomEnum(channels));
            n.setPriority(randomEnum(priorities));
            n.setStatus(randomEnum(statuses));
            n.setMessage(faker.lorem().sentence());
            n.setCreatedBy(indianName());
            n.setSentAt(Instant.now().minus(rnd.nextInt(30), ChronoUnit.DAYS));
            em.persist(n);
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
            a.setPerformedBy(indianName());
            a.setDetails(faker.lorem().sentence());
            em.persist(a);
        });
    }
}
