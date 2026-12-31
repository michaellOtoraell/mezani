package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Entity @Table(name="staff_users") @Getter @Setter
public class StaffUser extends BaseEntity {
  private UUID tenantId;
  @Column(unique = true) private String email;
  private String passwordHash;
  @Enumerated(EnumType.STRING) private Role role;
}
