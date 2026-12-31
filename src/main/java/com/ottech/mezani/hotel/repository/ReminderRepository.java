package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.Reminder;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {
  boolean existsByTenantIdAndDueDate(UUID tenantId, java.time.LocalDate dueDate);
}
