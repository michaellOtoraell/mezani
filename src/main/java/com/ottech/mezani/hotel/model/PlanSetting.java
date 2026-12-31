package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import lombok.*;

// A null limit means unlimited.
@Entity @Table(name="plan_settings") @Getter @Setter
public class PlanSetting extends BaseEntity {
  @Column(unique = true, length = 20) private String code;
  private int price;
  private Integer dishes, tables, staff;
  private boolean sales;
}
