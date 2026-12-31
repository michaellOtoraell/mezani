package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

// Kept even if the hotel is removed, so the same email cannot get a second trial.
@Entity @Table(name="trial_records") @Getter @Setter
public class TrialRecord extends BaseEntity {
  @Column(unique = true) private String emailKey;
  private String email;
  private UUID tenantId;
}
