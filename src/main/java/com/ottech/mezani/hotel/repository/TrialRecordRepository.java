package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.TrialRecord;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrialRecordRepository extends JpaRepository<TrialRecord, UUID> {
  boolean existsByEmailKey(String emailKey);
}
