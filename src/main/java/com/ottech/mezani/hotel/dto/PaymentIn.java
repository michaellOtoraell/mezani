package com.ottech.mezani.hotel.dto;

import com.ottech.mezani.hotel.model.Plan;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class PaymentIn {
  @NotNull private Plan plan;
  @Min(1) @Max(12) private int months;
}
