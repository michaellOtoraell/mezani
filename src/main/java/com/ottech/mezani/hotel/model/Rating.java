package com.ottech.mezani.hotel.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

// No guest details are stored. The order id only blocks a second rating and is never sent out.
@Entity @Table(name="ratings") @Getter @Setter
public class Rating extends BaseEntity {
  private UUID tenantId;
  @JsonIgnore @Column(unique = true) private UUID orderId;
  private int stars;
  @Column(length = 500) private String comment;
}
