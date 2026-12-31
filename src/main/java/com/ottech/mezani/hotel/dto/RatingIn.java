package com.ottech.mezani.hotel.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor
public class RatingIn {
  @Min(1) @Max(5) private int stars;
  @Size(max=500) private String comment;
}
