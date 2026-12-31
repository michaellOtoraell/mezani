package com.ottech.mezani.hotel.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class PlanIn {
  @NotNull @Min(0) @Max(100_000_000) private Integer price;
  @Min(0) private Integer dishes, tables, staff;
  private boolean sales;
}
