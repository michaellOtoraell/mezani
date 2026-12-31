package com.ottech.mezani.hotel.dto;

import com.ottech.mezani.hotel.model.PlanSetting;
import lombok.*;

@Getter
public class PlanView {
  private final String name;
  private final int price;
  private final Integer dishes, tables, staff;
  private final boolean sales;

  public PlanView(PlanSetting p) {
    name = p.getCode(); price = p.getPrice(); dishes = p.getDishes(); tables = p.getTables(); staff = p.getStaff(); sales = p.isSales();
  }
}
