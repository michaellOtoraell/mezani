package com.ottech.mezani.hotel.controller;

import com.ottech.mezani.hotel.helper.CategoryHelper;
import com.ottech.mezani.hotel.helper.QrCardHelper;
import com.ottech.mezani.hotel.dto.Stats;
import com.ottech.mezani.hotel.repository.CustomerOrderRepository;
import com.ottech.mezani.hotel.repository.MenuItemRepository;
import com.ottech.mezani.hotel.repository.HotelRepository;
import com.ottech.mezani.hotel.repository.DiningTableRepository;
import com.ottech.mezani.hotel.repository.StaffUserRepository;
import com.ottech.mezani.hotel.model.Role;
import com.ottech.mezani.hotel.model.MenuItem;
import com.ottech.mezani.hotel.model.DiningTable;
import com.ottech.mezani.hotel.model.StaffUser;
import com.ottech.mezani.hotel.dto.Staff;
import com.ottech.mezani.hotel.dto.ItemIn;
import com.ottech.mezani.hotel.dto.TableIn;
import com.ottech.mezani.hotel.dto.TableOut;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.validation.Valid;
import com.ottech.mezani.hotel.service.SubscriptionService;
import java.io.ByteArrayOutputStream;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequestMapping("/api/admin") @RequiredArgsConstructor
public class AdminController {
  private final MenuItemRepository menu;
  private final DiningTableRepository tables;
  private final HotelRepository hotels;
  private final StaffUserRepository users;
  private final PasswordEncoder passwords;
  private final CustomerOrderRepository orders;
  private final SubscriptionService subs;
  private final CategoryHelper categories;

  @GetMapping("/stats")
  public Stats stats(@AuthenticationPrincipal Jwt j) {
    var id = tenant(j);
    return new Stats(hotels.findById(id).orElseThrow().getName(), orders.countByTenantId(id), subs.planOf(id).isSales() ? orders.sales(id) : null);
  }

  @GetMapping("/tables")
  public List<TableOut> allTables(@AuthenticationPrincipal Jwt j) {
    return tables.findByTenantIdOrderByNumberAsc(tenant(j)).stream()
        .map(t -> new TableOut(t.getId(), t.getNumber(), url(t))).toList();
  }
  @Value("${app.base-url}") private String baseUrl;

  private static UUID tenant(Jwt j) { return UUID.fromString(j.getClaimAsString("tenant")); }

  @GetMapping("/menu")
  public List<MenuItem> list(@AuthenticationPrincipal Jwt j) { return menu.findByTenantIdOrderByCategoryAscNameAsc(tenant(j)); }

  @PostMapping("/menu")
  public MenuItem add(@AuthenticationPrincipal Jwt j, @Valid @RequestBody ItemIn in) {
    subs.require(menu.countByTenantId(tenant(j)), subs.planOf(tenant(j)).getDishes());
    var m = new MenuItem();
    m.setTenantId(tenant(j));
    return save(m, in);
  }

  @PutMapping("/menu/{id}")
  public MenuItem edit(@AuthenticationPrincipal Jwt j, @PathVariable("id") UUID id, @Valid @RequestBody ItemIn in) {
    return save(menu.findByIdAndTenantId(id, tenant(j)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)), in);
  }

  private MenuItem save(MenuItem m, ItemIn in) {
    m.setCategory(categories.canonical(menu.findByTenantIdOrderByCategoryAscNameAsc(m.getTenantId()).stream()
        .filter(x -> !x.getId().equals(m.getId())).toList(), in.getCategory())); m.setName(in.getName()); m.setDescription(in.getDescription());
    m.setPrice(in.getPrice()); m.setAvailable(in.isAvailable());
    return menu.save(m);
  }

  @PostMapping("/tables")
  public TableOut table(@AuthenticationPrincipal Jwt j, @Valid @RequestBody TableIn in) {
    subs.require(tables.countByTenantId(tenant(j)), subs.planOf(tenant(j)).getTables());
    var t = new DiningTable();
    t.setTenantId(tenant(j));
    t.setNumber(in.getNumber());
    t.setCode(UUID.randomUUID().toString().replace("-", ""));
    tables.save(t);
    return new TableOut(t.getId(), t.getNumber(), url(t));
  }

  @GetMapping(value = "/tables/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
  public byte[] qr(@AuthenticationPrincipal Jwt j, @PathVariable("id") UUID id) throws Exception {
    var t = tables.findByIdAndTenantId(id, tenant(j)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return QrCardHelper.card(hotels.findById(t.getTenantId()).orElseThrow().getName(), t.getNumber(), url(t));
  }

  private String url(DiningTable t) {
    return baseUrl + "/h/" + hotels.findById(t.getTenantId()).orElseThrow().getSlug() + "/t/" + t.getCode();
  }

  @PostMapping("/staff") @ResponseStatus(HttpStatus.CREATED)
  public void kitchenUser(@AuthenticationPrincipal Jwt j, @Valid @RequestBody Staff in) {
    subs.require(users.countByTenantIdAndRole(tenant(j), Role.KITCHEN), subs.planOf(tenant(j)).getStaff());
    var u = new StaffUser();
    u.setTenantId(tenant(j));
    u.setEmail(in.getEmail().toLowerCase(Locale.ROOT));
    u.setPasswordHash(passwords.encode(in.getPassword()));
    u.setRole(Role.KITCHEN);
    users.save(u);
  }
}
