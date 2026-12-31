package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Entity @Table(name="subscriptions") @Getter @Setter
public class Subscription extends BaseEntity {
  @Column(unique = true) private UUID tenantId;
  @Enumerated(EnumType.STRING) @Column(length = 20) private Plan plan;
  private LocalDate nextPayment;
}
