package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.CourierPartner;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CourierPartnerRepository extends JpaRepository<CourierPartner, UUID> {

    Optional<CourierPartner> findByCode(String code);

    List<CourierPartner> findByActiveTrue();
}
