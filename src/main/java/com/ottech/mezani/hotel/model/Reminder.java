package com.ottech.mezani.hotel.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Entity @Table(name="reminders", uniqueConstraints=@UniqueConstraint(columnNames={"tenantId","dueDate"})) @Getter @Setter
public class Reminder extends BaseEntity {
  private UUID tenantId;
  private LocalDate dueDate;
}
