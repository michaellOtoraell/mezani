package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.MenuItem;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {
  List<MenuItem> findByTenantIdOrderByCategoryAscNameAsc(UUID tenantId);
  Optional<MenuItem> findByIdAndTenantId(UUID id, UUID tenantId);
  long countByTenantId(UUID tenantId);
}
