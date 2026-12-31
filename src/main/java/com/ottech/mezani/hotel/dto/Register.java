package com.ottech.mezani.hotel.dto;

import com.ottech.mezani.hotel.model.Plan;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Register {
  private @NotBlank String hotelName;
  private @Pattern(regexp="[a-z0-9-]{3,40}") @NotNull String slug;
  private @Email @NotBlank String email;
  private @Size(min=8, max=72) @NotNull String password;
  private Plan plan;
}
