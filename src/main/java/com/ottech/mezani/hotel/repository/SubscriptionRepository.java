package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.Subscription;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {
  Optional<Subscription> findByTenantId(UUID tenantId);
}
