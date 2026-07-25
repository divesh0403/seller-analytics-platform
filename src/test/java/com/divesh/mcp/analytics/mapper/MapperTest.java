package com.divesh.mcp.analytics.mapper;

import com.divesh.mcp.analytics.entity.*;
import com.divesh.mcp.analytics.enums.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pure unit tests for the entity -> DTO mappers (no Spring context).
 */
class MapperTest {

    private final SellerMapper sellerMapper = new SellerMapper();
    private final SellerTierMapper sellerTierMapper = new SellerTierMapper();
    private final SellerAddressMapper sellerAddressMapper = new SellerAddressMapper();
    private final SellerPerformanceMapper sellerPerformanceMapper = new SellerPerformanceMapper();
    private final CategoryMapper categoryMapper = new CategoryMapper();
    private final BrandMapper brandMapper = new BrandMapper();
    private final ProductMapper productMapper = new ProductMapper();
    private final InventoryMapper inventoryMapper = new InventoryMapper();
    private final OrderMapper orderMapper = new OrderMapper();
    private final ShipmentMapper shipmentMapper = new ShipmentMapper();
    private final CommissionRuleMapper commissionRuleMapper = new CommissionRuleMapper();
    private final SellerRewardMapper sellerRewardMapper = new SellerRewardMapper();
    private final PayoutMapper payoutMapper = new PayoutMapper();

    @Test
    void mappersReturnNullForNull() {
        assertThat(sellerMapper.toDto(null)).isNull();
        assertThat(productMapper.toDto(null)).isNull();
        assertThat(orderMapper.toDto(null)).isNull();
        assertThat(shipmentMapper.toDto(null)).isNull();
        assertThat(payoutMapper.toDto(null)).isNull();
    }

    @Test
    void sellerAndTierMap() {
        SellerTier tier = new SellerTier();
        tier.setId(UUID.randomUUID());
        tier.setName(TierLevel.GOLD);
        tier.setMinMonthlySales(BigDecimal.TEN);
        tier.setCommissionDiscountRate(BigDecimal.ONE);

        assertThat(sellerTierMapper.toDto(tier).name()).isEqualTo(TierLevel.GOLD);

        Seller s = new Seller();
        s.setId(UUID.randomUUID());
        s.setSellerCode("SLR-1");
        s.setSellerName("Acme");
        s.setEmail("a@x.com");
        s.setStatus(SellerStatus.ACTIVE);
        s.setBusinessType(BusinessType.LLP);
        s.setOnboardingDate(LocalDate.now());
        s.setTier(tier);
        var dto = sellerMapper.toDto(s);
        assertThat(dto.sellerCode()).isEqualTo("SLR-1");
        assertThat(dto.tierId()).isEqualTo(tier.getId());
        assertThat(dto.status()).isEqualTo(SellerStatus.ACTIVE);
    }

    @Test
    void addressAndPerformanceMap() {
        Seller s = new Seller();
        s.setId(UUID.randomUUID());

        SellerAddress a = new SellerAddress();
        a.setId(UUID.randomUUID());
        a.setSeller(s);
        a.setType(AddressType.BILLING);
        a.setLine1("MG Road");
        assertThat(sellerAddressMapper.toDto(a).sellerId()).isEqualTo(s.getId());
        assertThat(sellerAddressMapper.toDto(a).type()).isEqualTo(AddressType.BILLING);

        SellerPerformance p = new SellerPerformance();
        p.setId(UUID.randomUUID());
        p.setSeller(s);
        p.setTotalSales(new BigDecimal("100.00"));
        p.setTotalOrders(3);
        assertThat(sellerPerformanceMapper.toDto(p).sellerId()).isEqualTo(s.getId());
        assertThat(sellerPerformanceMapper.toDto(p).totalOrders()).isEqualTo(3);
    }

    @Test
    void categoryBrandProductInventoryMap() {
        Category c = new Category();
        c.setId(UUID.randomUUID());
        c.setName("Electronics");
        assertThat(categoryMapper.toDto(c).name()).isEqualTo("Electronics");

        Brand b = new Brand();
        b.setId(UUID.randomUUID());
        b.setCode("BRD-1");
        b.setName("BrandX");
        assertThat(brandMapper.toDto(b).code()).isEqualTo("BRD-1");

        Seller seller = new Seller();
        seller.setId(UUID.randomUUID());
        Product p = new Product();
        p.setId(UUID.randomUUID());
        p.setName("Widget");
        p.setSku("SKU-1");
        p.setMrp(new BigDecimal("99.99"));
        p.setSellingPrice(new BigDecimal("79.99"));
        p.setStatus(ProductStatus.ACTIVE);
        p.setSeller(seller);
        p.setCategory(c);
        p.setBrand(b);
        p.setDimensions(new Dimensions(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
        var pd = productMapper.toDto(p);
        assertThat(pd.sku()).isEqualTo("SKU-1");
        assertThat(pd.sellerId()).isEqualTo(seller.getId());
        assertThat(pd.brandId()).isEqualTo(b.getId());
        assertThat(pd.dimensions().length()).isEqualByComparingTo("1");

        Warehouse w = new Warehouse();
        w.setId(UUID.randomUUID());
        Inventory inv = new Inventory();
        inv.setId(UUID.randomUUID());
        inv.setProduct(p);
        inv.setWarehouse(w);
        inv.setStock(10);
        inv.setReservedStock(2);
        inv.setAvailableStock(8);
        var invDto = inventoryMapper.toDto(inv);
        assertThat(invDto.productId()).isEqualTo(p.getId());
        assertThat(invDto.availableStock()).isEqualTo(8);
    }

    @Test
    void orderShipmentCommissionRewardPayoutMap() {
        Seller seller = new Seller();
        seller.setId(UUID.randomUUID());
        Customer customer = new Customer();
        customer.setId(UUID.randomUUID());

        Order o = new Order();
        o.setId(UUID.randomUUID());
        o.setOrderNumber("ORD-1");
        o.setSeller(seller);
        o.setCustomer(customer);
        o.setStatus(OrderStatus.DELIVERED);
        o.setPaymentMode(PaymentMode.UPI);
        o.setPaymentStatus(PaymentStatus.PAID);
        o.setOrderValue(new BigDecimal("100.00"));
        o.setTotalAmount(new BigDecimal("118.00"));
        var od = orderMapper.toDto(o);
        assertThat(od.orderNumber()).isEqualTo("ORD-1");
        assertThat(od.sellerId()).isEqualTo(seller.getId());
        assertThat(od.status()).isEqualTo(OrderStatus.DELIVERED);

        Warehouse w = new Warehouse();
        w.setId(UUID.randomUUID());
        Shipment sh = new Shipment();
        sh.setId(UUID.randomUUID());
        sh.setOrder(o);
        sh.setWarehouse(w);
        sh.setTrackingNumber("TRK-1");
        sh.setStatus(ShipmentStatus.DELIVERED);
        sh.setDimensions(new Dimensions(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN));
        var shd = shipmentMapper.toDto(sh);
        assertThat(shd.trackingNumber()).isEqualTo("TRK-1");
        assertThat(shd.orderId()).isEqualTo(o.getId());
        assertThat(shd.dimensions().height()).isEqualByComparingTo("10");

        SellerTier tier = new SellerTier();
        tier.setId(UUID.randomUUID());
        CommissionRule cr = new CommissionRule();
        cr.setId(UUID.randomUUID());
        cr.setTier(tier);
        cr.setCommissionRate(new BigDecimal("6.00"));
        cr.setEffectiveFrom(LocalDate.now());
        cr.setActive(true);
        var crd = commissionRuleMapper.toDto(cr);
        assertThat(crd.tierId()).isEqualTo(tier.getId());
        assertThat(crd.active()).isTrue();

        SellerReward r = new SellerReward();
        r.setId(UUID.randomUUID());
        r.setSeller(seller);
        r.setType(RewardType.CASHBACK);
        r.setAmount(new BigDecimal("50.00"));
        r.setAwardedAt(Instant.now());
        var rd = sellerRewardMapper.toDto(r);
        assertThat(rd.sellerId()).isEqualTo(seller.getId());
        assertThat(rd.type()).isEqualTo(RewardType.CASHBACK);

        Payout pay = new Payout();
        pay.setId(UUID.randomUUID());
        pay.setSeller(seller);
        pay.setAmount(new BigDecimal("1000.00"));
        pay.setStatus(PayoutStatus.COMPLETED);
        var payd = payoutMapper.toDto(pay);
        assertThat(payd.sellerId()).isEqualTo(seller.getId());
        assertThat(payd.status()).isEqualTo(PayoutStatus.COMPLETED);
    }
}
