package com.ottech.mezani.hotel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ItemIn {
  private @NotBlank String category;
  private @NotBlank String name;
  private String description;
  private @NotNull @Positive BigDecimal price;
  private boolean available;
}
