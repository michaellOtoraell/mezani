package com.ottech.mezani.hotel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Staff {
  private @Email @NotBlank String email;
  private @Size(min=8, max=72) @NotNull String password;
}
