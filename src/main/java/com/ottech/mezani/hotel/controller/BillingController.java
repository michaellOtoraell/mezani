package com.ottech.mezani.hotel.controller;

import com.ottech.mezani.hotel.model.TrialRecord;
import com.ottech.mezani.hotel.service.TrialService;
import com.ottech.mezani.hotel.model.Payment;
import com.ottech.mezani.hotel.repository.PaymentRepository;
import com.ottech.mezani.hotel.dto.PlanIn;
import com.ottech.mezani.hotel.service.PlanService;
import com.ottech.mezani.hotel.dto.PaymentIn;
import com.ottech.mezani.hotel.dto.PlanView;
import com.ottech.mezani.hotel.dto.SubscriptionView;
import com.ottech.mezani.hotel.model.Plan;
import com.ottech.mezani.hotel.model.Subscription;
import com.ottech.mezani.hotel.repository.HotelRepository;
import com.ottech.mezani.hotel.service.SubscriptionService;
import jakarta.validation.Valid;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @RequiredArgsConstructor
public class BillingController {
  private final SubscriptionService service;
  private final HotelRepository hotels;
  private final TrialService trialService;

  @GetMapping("/api/platform/trials")
  public List<TrialRecord> trials() { return trialService.all(); }
  private final PaymentRepository payments;

  @GetMapping("/api/platform/payments")
  public List<Payment> history() { return payments.findAll(); }
  private final PlanService planService;

  @PutMapping("/api/platform/plans/{plan}")
  public PlanView savePlan(@PathVariable("plan") Plan plan, @Valid @RequestBody PlanIn in) {
    return new PlanView(planService.update(plan, in));
  }

  @GetMapping("/api/public/plans")
  public List<PlanView> plans() { return Arrays.stream(Plan.values()).map(p -> new PlanView(planService.get(p))).toList(); }

  @GetMapping("/api/admin/subscription")
  public SubscriptionView mine(@AuthenticationPrincipal Jwt j) { return view(service.of(UUID.fromString(j.getClaimAsString("tenant")))); }

  @GetMapping("/api/platform/subscriptions")
  public List<SubscriptionView> all() { return hotels.findAll().stream().map(h -> view(service.of(h.getId()))).toList(); }

  @GetMapping("/api/platform/reminders")
  public List<SubscriptionView> reminders() { return service.due().stream().map(this::view).toList(); }

  @PostMapping("/api/platform/hotels/{id}/payments")
  public void pay(@PathVariable("id") UUID id, @Valid @RequestBody PaymentIn in) {
    if (!hotels.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    service.pay(id, in.getPlan(), in.getMonths());
  }

  private SubscriptionView view(Subscription s) {
    return new SubscriptionView(s.getTenantId(), hotels.findById(s.getTenantId()).orElseThrow().getName(),
        s.getPlan().name(), planService.get(s.getPlan()).getPrice(), s.getNextPayment());
  }
}
