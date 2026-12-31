package com.ottech.mezani.hotel.dto;

import com.ottech.mezani.hotel.model.OrderStatus;
import com.ottech.mezani.hotel.model.CustomerOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderView {
  private UUID id;
  private UUID tenantId;
  private String table;
  private OrderStatus status;
  private String reason;
  private BigDecimal total;
  private Instant createdAt;
  private List<LineOut> items;

  public static OrderView of(CustomerOrder o) {
    return new OrderView(o.getId(), o.getTenantId(), o.getTableNumber(), o.getStatus(), o.getStatusReason(),
        o.getTotal(), o.getCreatedAt(), o.getItems().stream()
        .map(i -> new LineOut(i.getName(), i.getQuantity(), i.getUnitPrice(), i.getNote())).toList());
  }
}
