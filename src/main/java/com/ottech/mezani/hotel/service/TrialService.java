package com.ottech.mezani.hotel.service;

import com.ottech.mezani.hotel.model.Role;
import com.ottech.mezani.hotel.model.StaffUser;
import com.ottech.mezani.hotel.model.TrialRecord;
import com.ottech.mezani.hotel.repository.StaffUserRepository;
import com.ottech.mezani.hotel.repository.TrialRecordRepository;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service @RequiredArgsConstructor
public class TrialService {
  private final TrialRecordRepository records;
  private final StaffUserRepository users;

  // name+anything@x.com is the same inbox as name@x.com, and Gmail also ignores dots.
  static String key(String email) {
    var parts = email.trim().toLowerCase(Locale.ROOT).split("@", 2);
    var name = parts[0].split("\\+", 2)[0];
    var domain = parts[1].equals("googlemail.com") ? "gmail.com" : parts[1];
    return (domain.equals("gmail.com") ? name.replace(".", "") : name) + "@" + domain;
  }

  public void claim(String email, UUID tenant) {
    if (records.existsByEmailKey(key(email)))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "This email has already used a free trial. Contact us to subscribe.");
    save(email, tenant);
  }

  public List<TrialRecord> all() { return records.findAll(); }

  private void save(String email, UUID tenant) {
    var r = new TrialRecord();
    r.setEmail(email);
    r.setEmailKey(key(email));
    r.setTenantId(tenant);
    records.save(r);
  }

  // Records hotels that registered before this check existed.
  @EventListener(ApplicationReadyEvent.class)
  public void backfill() {
    for (StaffUser u : users.findAll())
      if (u.getRole() == Role.HOTEL_ADMIN && !records.existsByEmailKey(key(u.getEmail()))) save(u.getEmail(), u.getTenantId());
  }
}
