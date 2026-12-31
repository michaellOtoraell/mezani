package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.DiningTable;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface DiningTableRepository extends JpaRepository<DiningTable, UUID> {
  Optional<DiningTable> findByCodeAndTenantId(String code, UUID tenantId);
  Optional<DiningTable> findByIdAndTenantId(UUID id, UUID tenantId);
  long countByTenantId(UUID tenantId);
  List<DiningTable> findByTenantIdOrderByNumberAsc(UUID tenantId);
}
