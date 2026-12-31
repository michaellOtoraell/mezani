package com.ottech.mezani.shared.dto;

import lombok.*;

@Getter @AllArgsConstructor
public class ApiResponse<T> {
  private boolean success;
  private String message;
  private T data;
}
