package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;
import org.hibernate.annotations.*;

@MappedSuperclass @Getter @Setter
public abstract class BaseEntity {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @CreationTimestamp private Instant createdAt;
  @UpdateTimestamp private Instant updatedAt;
}
