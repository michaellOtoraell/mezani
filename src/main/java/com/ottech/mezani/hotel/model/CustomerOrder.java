package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name="orders", uniqueConstraints=@UniqueConstraint(columnNames={"tenantId","requestKey"}), indexes=@Index(columnList="tenantId,createdAt")) @Getter @Setter
public class CustomerOrder extends BaseEntity {
  private UUID tenantId;
  private UUID requestKey;
  private String tableNumber, statusReason;
  @Enumerated(EnumType.STRING) private OrderStatus status = OrderStatus.PENDING;
  private BigDecimal total;
  @Version private long version;
  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
  private List<OrderItem> items = new ArrayList<>();
}
