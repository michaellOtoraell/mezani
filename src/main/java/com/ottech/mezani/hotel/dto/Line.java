package com.ottech.mezani.hotel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Line {
  private @NotNull UUID itemId;
  private @Min(1) @Max(50) int quantity;
  private @Size(max=200) String note;
}
