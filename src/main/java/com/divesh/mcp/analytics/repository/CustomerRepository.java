package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Customer;
import com.divesh.mcp.analytics.enums.CustomerStatus;
import com.divesh.mcp.analytics.enums.MembershipTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByEmail(String email);

    List<Customer> findByStatus(CustomerStatus status);

    List<Customer> findByMembership(MembershipTier membership);
}
