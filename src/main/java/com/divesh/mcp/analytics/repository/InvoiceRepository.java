package com.divesh.mcp.analytics.repository;

import com.divesh.mcp.analytics.entity.Invoice;
import com.divesh.mcp.analytics.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findBySellerId(UUID sellerId);

    List<Invoice> findByStatus(InvoiceStatus status);
}
