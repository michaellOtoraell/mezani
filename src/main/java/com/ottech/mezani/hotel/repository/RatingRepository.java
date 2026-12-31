package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.Rating;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, UUID> {
  List<Rating> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
  boolean existsByOrderId(UUID orderId);
}
