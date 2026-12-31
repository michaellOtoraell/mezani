package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.OrderStatus;
import com.ottech.mezani.hotel.model.CustomerOrder;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, UUID> {
  @EntityGraph(attributePaths = "items")
  Optional<CustomerOrder> findByTenantIdAndRequestKey(UUID tenantId, UUID requestKey);
  Optional<CustomerOrder> findByIdAndTenantId(UUID id, UUID tenantId);
  @EntityGraph(attributePaths = "items")
  List<CustomerOrder> findByTenantIdAndStatusInOrderByCreatedAtAsc(UUID tenantId, Collection<OrderStatus> statuses);
  long countByTenantId(UUID tenantId);
  @Query("select coalesce(sum(o.total), 0) from CustomerOrder o where o.tenantId = ?1 and o.status in (com.ottech.mezani.hotel.model.OrderStatus.SERVED, com.ottech.mezani.hotel.model.OrderStatus.COMPLETED)")
  java.math.BigDecimal sales(UUID tenantId);
}
