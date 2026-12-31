package com.ottech.mezani.hotel.controller;

import com.ottech.mezani.hotel.dto.HotelRow;
import com.ottech.mezani.hotel.dto.Staff;
import com.ottech.mezani.hotel.dto.Login;
import com.ottech.mezani.hotel.dto.Token;
import com.ottech.mezani.hotel.model.PlatformOwner;
import com.ottech.mezani.hotel.repository.*;
import jakarta.validation.Valid;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequiredArgsConstructor
public class PlatformController {
  private final PlatformOwnerRepository owners;
  private final HotelRepository hotels;
  private final MenuItemRepository menu;
  private final DiningTableRepository tables;
  private final CustomerOrderRepository orders;
  private final PasswordEncoder passwords;
  private final JwtEncoder jwt;

  @GetMapping("/api/auth/owner/exists")
  public boolean exists() { return owners.count() > 0; }

  // Only the first owner can sign up. Do this before exposing the server.
  @PostMapping("/api/auth/owner/setup")
  public synchronized Token setup(@Valid @RequestBody Staff in) {
    if (exists()) throw new ResponseStatusException(HttpStatus.CONFLICT, "An owner already exists");
    var o = new PlatformOwner();
    o.setEmail(in.getEmail().toLowerCase(Locale.ROOT));
    o.setPasswordHash(passwords.encode(in.getPassword()));
    return token(owners.save(o));
  }

  @PostMapping("/api/auth/owner/login")
  public Token login(@Valid @RequestBody Login in) {
    return owners.findByEmail(in.getEmail().toLowerCase(Locale.ROOT))
        .filter(o -> passwords.matches(in.getPassword(), o.getPasswordHash())).map(this::token)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
  }

  @GetMapping("/api/platform/hotels")
  public List<HotelRow> list() {
    return hotels.findAll().stream().map(h -> new HotelRow(h.getId(), h.getName(), h.getSlug(), h.isActive(),
        menu.countByTenantId(h.getId()), tables.countByTenantId(h.getId()), orders.countByTenantId(h.getId()))).toList();
  }

  @PatchMapping("/api/platform/hotels/{id}")
  public void setActive(@PathVariable("id") UUID id, @RequestParam("active") boolean active) {
    var h = hotels.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    h.setActive(active);
    hotels.save(h);
  }

  private Token token(PlatformOwner o) {
    var claims = JwtClaimsSet.builder().subject(o.getId().toString()).claim("role", "PLATFORM_OWNER")
        .issuedAt(Instant.now()).expiresAt(Instant.now().plus(Duration.ofHours(12))).build();
    return new Token(jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue(), null);
  }
}
