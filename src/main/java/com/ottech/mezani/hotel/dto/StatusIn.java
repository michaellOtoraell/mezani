package com.ottech.mezani.hotel.dto;

import com.ottech.mezani.hotel.model.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class StatusIn {
  private @NotNull OrderStatus status;
  private @Size(max=200) String reason;
}
