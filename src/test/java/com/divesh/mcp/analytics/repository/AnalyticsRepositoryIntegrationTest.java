package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Customer;
import com.divesh.mcp.analytics.entity.Order;
import com.divesh.mcp.analytics.entity.Seller;
import com.divesh.mcp.analytics.entity.SellerTier;
import com.divesh.mcp.analytics.enums.BusinessType;
import com.divesh.mcp.analytics.enums.CustomerStatus;
import com.divesh.mcp.analytics.enums.MembershipTier;
import com.divesh.mcp.analytics.enums.OrderStatus;
import com.divesh.mcp.analytics.enums.PaymentMode;
import com.divesh.mcp.analytics.enums.PaymentStatus;
import com.divesh.mcp.analytics.enums.SellerStatus;
import com.divesh.mcp.analytics.enums.TierLevel;
import com.divesh.mcp.analytics.repository.projection.LabelValueView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the native-SQL analytics queries against a real MySQL (Testcontainers)
 * with the Flyway-built schema — coverage H2 can't provide.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class AnalyticsRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @Autowired
    private AnalyticsRepository analyticsRepository;
    @Autowired
    private SellerTierRepository sellerTierRepository;
    @Autowired
    private SellerRepository sellerRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private OrderRepository orderRepository;

    @Test
    void nativeAnalyticsQueriesAggregateOverRealSchema() {
        SellerTier tier = new SellerTier();
        tier.setName(TierLevel.GOLD);
        tier.setMinMonthlySales(BigDecimal.ZERO);
        tier.setCommissionDiscountRate(BigDecimal.ZERO);
        sellerTierRepository.save(tier);

        Seller seller = new Seller();
        seller.setSellerCode("SLR-IT-1");
        seller.setSellerName("IT Seller");
        seller.setLegalName("IT Seller Pvt Ltd");
        seller.setEmail("itseller@example.com");
        seller.setMobile("9000000000");
        seller.setGstNumber("27ABCDE1234Z1Z5");
        seller.setPanNumber("ABCDE1234Z");
        seller.setBusinessType(BusinessType.PRIVATE_LIMITED);
        seller.setOnboardingDate(LocalDate.now());
        seller.setStatus(SellerStatus.ACTIVE);
        seller.setTier(tier);
        seller.setCity("Mumbai");
        seller.setState("Maharashtra");
        seller.setCountry("India");
        seller.setKycVerified(true);
        seller.setBankVerified(true);
        sellerRepository.save(seller);

        Customer customer = new Customer();
        customer.setName("IT Customer");
        customer.setEmail("itcustomer@example.com");
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setMembership(MembershipTier.GOLD);
        customer.setWalletBalance(BigDecimal.ZERO);
        customerRepository.save(customer);

        orderRepository.save(order(seller, customer, "ORD-IT-1", new BigDecimal("1000.00")));
        orderRepository.save(order(seller, customer, "ORD-IT-2", new BigDecimal("500.00")));

        var topSellers = analyticsRepository.topSellers(10);
        assertThat(topSellers).hasSize(1);
        assertThat(topSellers.get(0).getLabel()).isEqualTo("IT Seller");
        assertThat(topSellers.get(0).getAmount()).isEqualByComparingTo("1500.00");
        assertThat(topSellers.get(0).getMetricCount()).isEqualTo(2L);

        assertThat(analyticsRepository.revenueByState())
                .extracting(LabelValueView::getLabel).contains("Maharashtra");

        assertThat(analyticsRepository.ordersByStatus())
                .anySatisfy(v -> {
                    assertThat(v.getLabel()).isEqualTo("DELIVERED");
                    assertThat(v.getMetricCount()).isEqualTo(2L);
                });
    }

    private Order order(Seller seller, Customer customer, String number, BigDecimal amount) {
        Order o = new Order();
        o.setOrderNumber(number);
        o.setSeller(seller);
        o.setCustomer(customer);
        o.setStatus(OrderStatus.DELIVERED);
        o.setPaymentMode(PaymentMode.UPI);
        o.setPaymentStatus(PaymentStatus.PAID);
        o.setOrderValue(amount);
        o.setTotalAmount(amount);
        o.setPlacedAt(Instant.now());
        return o;
    }
}
