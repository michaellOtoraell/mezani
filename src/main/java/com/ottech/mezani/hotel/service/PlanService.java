package com.ottech.mezani.hotel.service;

import com.ottech.mezani.hotel.dto.PlanIn;
import com.ottech.mezani.hotel.model.Plan;
import com.ottech.mezani.hotel.model.PlanSetting;
import com.ottech.mezani.hotel.repository.PlanSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class PlanService {
  private final PlanSettingRepository settings;

  // The values in Plan.java are only the starting values. After that the database wins.
  public synchronized PlanSetting get(Plan plan) {
    return settings.findByCode(plan.name()).orElseGet(() -> {
      var p = new PlanSetting();
      p.setCode(plan.name());
      p.setPrice(plan.price);
      p.setDishes(plan == Plan.GOLD ? null : plan.dishes);
      p.setTables(plan == Plan.GOLD ? null : plan.tables);
      p.setStaff(plan == Plan.GOLD ? null : plan.staff);
      p.setSales(plan.sales);
      return settings.save(p);
    });
  }

  public PlanSetting update(Plan plan, PlanIn in) {
    var p = get(plan);
    p.setPrice(in.getPrice());
    p.setDishes(in.getDishes());
    p.setTables(in.getTables());
    p.setStaff(in.getStaff());
    p.setSales(in.isSales());
    return settings.save(p);
  }
}
