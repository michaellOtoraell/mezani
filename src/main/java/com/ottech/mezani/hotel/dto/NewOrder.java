package com.ottech.mezani.hotel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class NewOrder {
  private @NotNull UUID requestKey;
  private @NotEmpty @Size(max=40) List<@Valid @NotNull Line> lines;
}
