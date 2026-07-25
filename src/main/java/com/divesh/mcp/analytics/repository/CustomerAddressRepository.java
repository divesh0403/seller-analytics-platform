package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.CustomerAddress;
import com.divesh.mcp.analytics.enums.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, UUID> {

    List<CustomerAddress> findByCustomerId(UUID customerId);

    List<CustomerAddress> findByCustomerIdAndType(UUID customerId, AddressType type);
}
