package com.ottech.mezani.hotel.helper;

import com.ottech.mezani.hotel.model.MenuItem;
import com.ottech.mezani.hotel.repository.MenuItemRepository;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class CategoryHelper {
  private final MenuItemRepository menu;

  // "cold  drinks" joins an existing "Cold Drinks". A new name gets capital first letters.
  public String canonical(Collection<MenuItem> others, String input) {
    var clean = input.trim().replaceAll("\\s+", " ");
    return others.stream().map(MenuItem::getCategory).filter(clean::equalsIgnoreCase).findFirst()
        .orElseGet(() -> Arrays.stream(clean.split(" "))
            .map(w -> Character.toUpperCase(w.charAt(0)) + w.substring(1))
            .reduce((a, b) -> a + " " + b).orElse(clean));
  }

  // Merges duplicates that were saved before this rule existed.
  @EventListener(ApplicationReadyEvent.class)
  public void tidy() {
    var seen = new HashMap<UUID, List<MenuItem>>();
    for (var item : menu.findAll()) {
      var others = seen.computeIfAbsent(item.getTenantId(), k -> new ArrayList<>());
      var name = canonical(others, item.getCategory());
      if (!name.equals(item.getCategory())) {
        item.setCategory(name);
        menu.save(item);
      }
      others.add(item);
    }
  }
}
