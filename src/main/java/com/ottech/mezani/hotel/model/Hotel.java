package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name="hotels") @Getter @Setter
public class Hotel extends BaseEntity {
  private String name;
  @Column(unique = true) private String slug;
  private boolean active = true;
}
