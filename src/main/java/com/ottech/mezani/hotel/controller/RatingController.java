package com.ottech.mezani.hotel.controller;

import com.ottech.mezani.hotel.dto.RatingIn;
import com.ottech.mezani.hotel.model.OrderStatus;
import com.ottech.mezani.hotel.model.Rating;
import com.ottech.mezani.hotel.repository.CustomerOrderRepository;
import com.ottech.mezani.hotel.repository.RatingRepository;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequiredArgsConstructor
public class RatingController {
  private final RatingRepository ratings;
  private final CustomerOrderRepository orders;

  @PostMapping("/api/public/orders/{id}/rating")
  public void rate(@PathVariable("id") UUID id, @Valid @RequestBody RatingIn in) {
    var order = orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (order.getStatus() != OrderStatus.SERVED && order.getStatus() != OrderStatus.COMPLETED)
      throw new ResponseStatusException(HttpStatus.CONFLICT, "You can rate after your order is served");
    if (ratings.existsByOrderId(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "This order is already rated");
    var r = new Rating();
    r.setTenantId(order.getTenantId());
    r.setOrderId(id);
    r.setStars(in.getStars());
    r.setComment(in.getComment());
    ratings.save(r);
  }

  @GetMapping("/api/admin/ratings")
  public List<Rating> mine(@AuthenticationPrincipal Jwt j) {
    return ratings.findByTenantIdOrderByCreatedAtDesc(UUID.fromString(j.getClaimAsString("tenant")));
  }
}
