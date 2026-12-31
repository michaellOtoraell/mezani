package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.Payment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
  boolean existsByTenantId(UUID tenantId);
}
