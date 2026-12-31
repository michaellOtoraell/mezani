package com.ottech.mezani.hotel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class LineOut {
  private String name;
  private int quantity;
  private BigDecimal unitPrice;
  private String note;
}
