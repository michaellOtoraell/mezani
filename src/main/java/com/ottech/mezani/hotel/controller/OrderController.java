package com.ottech.mezani.hotel.controller;

import com.ottech.mezani.hotel.repository.MenuItemRepository;
import com.ottech.mezani.hotel.repository.HotelRepository;
import com.ottech.mezani.hotel.service.OrderService;
import com.ottech.mezani.hotel.model.MenuItem;
import com.ottech.mezani.hotel.dto.NewOrder;
import com.ottech.mezani.hotel.dto.StatusIn;
import com.ottech.mezani.hotel.dto.OrderView;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequiredArgsConstructor
public class OrderController {
  private final OrderService service;
  private final HotelRepository hotels;
  private final MenuItemRepository menu;

  @GetMapping("/api/public/h/{slug}/menu")
  public List<MenuItem> menu(@PathVariable("slug") String slug) {
    var hotel = hotels.findBySlugAndActiveTrue(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return menu.findByTenantIdOrderByCategoryAscNameAsc(hotel.getId()).stream().filter(MenuItem::isAvailable).toList();
  }
  @PostMapping("/api/public/h/{slug}/t/{code}/orders")
  public OrderView place(@PathVariable("slug") String slug, @PathVariable("code") String code, @Valid @RequestBody NewOrder in) {
    return service.place(slug, code, in);
  }
  @GetMapping("/api/public/orders/{id}")
  public OrderView track(@PathVariable("id") UUID id) { return service.track(id); }

  @GetMapping("/api/kitchen/orders")
  public List<OrderView> queue(@AuthenticationPrincipal Jwt j) { return service.queue(UUID.fromString(j.getClaimAsString("tenant"))); }

  @PatchMapping("/api/kitchen/orders/{id}")
  public OrderView move(@AuthenticationPrincipal Jwt j, @PathVariable("id") UUID id, @Valid @RequestBody StatusIn in) {
    return service.move(UUID.fromString(j.getClaimAsString("tenant")), id, in);
  }
}
