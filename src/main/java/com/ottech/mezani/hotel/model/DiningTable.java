package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name="dining_tables", uniqueConstraints=@UniqueConstraint(columnNames={"tenantId","number"})) @Getter @Setter
public class DiningTable extends BaseEntity {
  private UUID tenantId;
  private String number;
  @Column(unique = true) private String code;
}
