package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.StaffUser;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface StaffUserRepository extends JpaRepository<StaffUser, UUID> {
  Optional<StaffUser> findByEmail(String email);
  long countByTenantIdAndRole(UUID tenantId, com.ottech.mezani.hotel.model.Role role);
}
