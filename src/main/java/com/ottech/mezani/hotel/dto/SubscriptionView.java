package com.ottech.mezani.hotel.dto;

import java.time.LocalDate;
import java.util.UUID;
import lombok.*;

@Getter @AllArgsConstructor
public class SubscriptionView {
  private UUID hotelId;
  private String hotelName, plan;
  private int price;
  private LocalDate nextPayment;
}
