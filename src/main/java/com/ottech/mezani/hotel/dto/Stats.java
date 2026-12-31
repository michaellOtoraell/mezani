package com.ottech.mezani.hotel.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter @AllArgsConstructor
public class Stats {
  private String hotelName;
  private long orders;
  private BigDecimal sales;
}
