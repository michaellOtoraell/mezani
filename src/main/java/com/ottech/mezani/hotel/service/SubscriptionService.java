package com.ottech.mezani.hotel.service;

import com.ottech.mezani.hotel.model.PlanSetting;
import com.ottech.mezani.hotel.model.*;
import com.ottech.mezani.hotel.repository.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service @RequiredArgsConstructor
public class SubscriptionService {
  public static final ZoneId ZONE = ZoneId.of("Africa/Dar_es_Salaam");
  private final SubscriptionRepository subscriptions;
  private final PaymentRepository payments;
  private final ReminderRepository reminders;
  private final HotelRepository hotels;
  private final PlanService plans;

  public PlanSetting planOf(UUID tenant) { return plans.get(of(tenant).getPlan()); }

  // New hotels get a 14 day trial on Basic.
  public synchronized Subscription of(UUID tenant) {
    return subscriptions.findByTenantId(tenant).orElseGet(() -> {
      var s = new Subscription();
      s.setTenantId(tenant);
      s.setPlan(Plan.BASIC);
      s.setNextPayment(LocalDate.now(ZONE).plusDays(14));
      return subscriptions.save(s);
    });
  }

  public boolean trialEnded(UUID tenant) {
    return !payments.existsByTenantId(tenant) && of(tenant).getNextPayment().isBefore(LocalDate.now(ZONE));
  }

  public void start(UUID tenant, Plan plan) {
    var s = of(tenant);
    s.setPlan(plan == null ? Plan.BASIC : plan);
    subscriptions.save(s);
  }

  public void require(long used, Integer limit) {
    if (limit != null && used >= limit) throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Your plan limit is reached. Upgrade your plan.");
  }

  public void pay(UUID tenant, Plan plan, int months) {
    var s = of(tenant);
    var today = LocalDate.now(ZONE);
    var from = s.getNextPayment().isAfter(today) ? s.getNextPayment() : today;
    s.setPlan(plan);
    s.setNextPayment(from.plusMonths(months));
    subscriptions.save(s);
    var p = new Payment();
    p.setTenantId(tenant); p.setPlan(plan.name()); p.setMonths(months);
    p.setAmount(plans.get(plan).getPrice() * months); p.setPaidUntil(s.getNextPayment());
    payments.save(p);
  }

  @EventListener(ApplicationReadyEvent.class)
  @Scheduled(cron = "${app.reminder-cron:0 0 7 * * *}", zone = "Africa/Dar_es_Salaam")
  public void createReminders() {
    var limit = LocalDate.now(ZONE).plusDays(7);
    for (var hotel : hotels.findAll()) {
      var s = of(hotel.getId());
      if (!s.getNextPayment().isAfter(limit) && !reminders.existsByTenantIdAndDueDate(hotel.getId(), s.getNextPayment())) {
        var r = new Reminder();
        r.setTenantId(hotel.getId());
        r.setDueDate(s.getNextPayment());
        reminders.save(r);
      }
    }
  }

  // Reminders that are still unpaid.
  public List<Subscription> due() {
    return reminders.findAll().stream().map(r -> Map.entry(r, of(r.getTenantId())))
        .filter(e -> e.getKey().getDueDate().equals(e.getValue().getNextPayment())).map(Map.Entry::getValue).toList();
  }
}
