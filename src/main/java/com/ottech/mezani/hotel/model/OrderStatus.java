package com.ottech.mezani.hotel.model;

public enum OrderStatus {
  PENDING, ACCEPTED, PREPARING, READY, SERVED, COMPLETED, CANCELLED, REJECTED;

  public boolean canBecome(OrderStatus next) {
    return switch (this) {
      case PENDING -> next == ACCEPTED || next == REJECTED;
      case ACCEPTED -> next == PREPARING || next == CANCELLED;
      case PREPARING -> next == READY || next == CANCELLED;
      case READY -> next == SERVED;
      case SERVED -> next == COMPLETED;
      default -> false;
    };
  }
}
