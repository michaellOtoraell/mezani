package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Entity @Table(name="payments") @Getter @Setter
public class Payment extends BaseEntity {
  private UUID tenantId;
  private String plan;
  private int amount, months;
  private LocalDate paidUntil;
}
