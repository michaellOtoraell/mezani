package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="platform_owners") @Getter @Setter
public class PlatformOwner extends BaseEntity {
  @Column(unique = true) private String email;
  private String passwordHash;
}
