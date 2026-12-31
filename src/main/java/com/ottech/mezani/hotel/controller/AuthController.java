package com.ottech.mezani.hotel.controller;

import com.ottech.mezani.hotel.service.SubscriptionService;
import com.ottech.mezani.hotel.service.TrialService;
import com.ottech.mezani.hotel.repository.HotelRepository;
import com.ottech.mezani.hotel.repository.StaffUserRepository;
import com.ottech.mezani.hotel.model.Role;
import com.ottech.mezani.hotel.model.Hotel;
import com.ottech.mezani.hotel.model.StaffUser;
import com.ottech.mezani.hotel.dto.Register;
import com.ottech.mezani.hotel.dto.Login;
import com.ottech.mezani.hotel.dto.Token;
import jakarta.validation.Valid;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
  private final HotelRepository hotels;
  private final StaffUserRepository users;
  private final PasswordEncoder passwords;
  private final JwtEncoder jwt;
  private final TrialService trials;
  private final SubscriptionService subs;

  @PostMapping("/register") @Transactional
  public Token register(@Valid @RequestBody Register in) {
    var email = in.getEmail().toLowerCase(Locale.ROOT);
    if (hotels.existsBySlug(in.getSlug()) || users.findByEmail(email).isPresent())
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Slug or email already used");
    var hotel = new Hotel();
    hotel.setName(in.getHotelName());
    hotel.setSlug(in.getSlug());
    hotels.save(hotel);
    trials.claim(email, hotel.getId());
    subs.start(hotel.getId(), in.getPlan());
    var user = new StaffUser();
    user.setTenantId(hotel.getId());
    user.setEmail(email);
    user.setPasswordHash(passwords.encode(in.getPassword()));
    user.setRole(Role.HOTEL_ADMIN);
    return token(users.save(user));
  }

  @PostMapping("/login")
  public Token login(@Valid @RequestBody Login in) {
    return users.findByEmail(in.getEmail().toLowerCase(Locale.ROOT))
        .filter(u -> passwords.matches(in.getPassword(), u.getPasswordHash()))
        .filter(u -> hotels.findById(u.getTenantId()).map(Hotel::isActive).orElse(false))
        .map(this::token)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
  }

  private Token token(StaffUser u) {
    var claims = JwtClaimsSet.builder().subject(u.getId().toString())
        .claim("tenant", u.getTenantId().toString()).claim("role", u.getRole().name())
        .issuedAt(Instant.now()).expiresAt(Instant.now().plus(Duration.ofHours(12))).build();
    var header = JwsHeader.with(MacAlgorithm.HS256).build();
    return new Token(jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(), u.getTenantId());
  }
}
