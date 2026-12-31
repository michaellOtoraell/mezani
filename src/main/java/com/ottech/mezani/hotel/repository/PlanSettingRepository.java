package com.ottech.mezani.hotel.repository;

import com.ottech.mezani.hotel.model.PlanSetting;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanSettingRepository extends JpaRepository<PlanSetting, UUID> {
  Optional<PlanSetting> findByCode(String code);
}
