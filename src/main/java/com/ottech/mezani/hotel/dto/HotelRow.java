package com.ottech.mezani.hotel.dto;

import lombok.*;
import java.util.UUID;

@Getter @AllArgsConstructor
public class HotelRow {
  private UUID id;
  private String name;
  private String slug;
  private boolean active;
  private long dishes;
  private long tables;
  private long orders;
}
