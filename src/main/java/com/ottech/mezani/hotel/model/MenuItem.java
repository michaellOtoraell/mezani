package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name="menu_items", indexes=@Index(columnList="tenantId")) @Getter @Setter
public class MenuItem extends BaseEntity {
  private UUID tenantId;
  private String category, name, description;
  private BigDecimal price;
  private boolean available = true;
}
