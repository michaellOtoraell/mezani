package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name="order_items") @Getter @Setter
public class OrderItem extends BaseEntity {
  @ManyToOne(fetch = FetchType.LAZY, optional = false) private CustomerOrder order;
  private String name, note;
  private BigDecimal unitPrice;
  private int quantity;
}
