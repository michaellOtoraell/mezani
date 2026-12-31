package com.ottech.mezani.hotel.service;

import com.ottech.mezani.hotel.repository.MenuItemRepository;
import com.ottech.mezani.hotel.repository.HotelRepository;
import com.ottech.mezani.hotel.repository.DiningTableRepository;
import com.ottech.mezani.hotel.repository.CustomerOrderRepository;
import com.ottech.mezani.hotel.model.MenuItem;
import com.ottech.mezani.hotel.model.OrderStatus;
import com.ottech.mezani.hotel.model.CustomerOrder;
import com.ottech.mezani.hotel.model.OrderItem;
import com.ottech.mezani.hotel.dto.NewOrder;
import com.ottech.mezani.hotel.dto.StatusIn;
import com.ottech.mezani.hotel.dto.OrderView;
import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;

@Service @Transactional @RequiredArgsConstructor
public class OrderService {
  private final CustomerOrderRepository orders;
  private final MenuItemRepository menu;
  private final DiningTableRepository tables;
  private final HotelRepository hotels;
  private final SubscriptionService subs;
  private final ApplicationEventPublisher events;

  public OrderView place(String slug, String code, NewOrder in) {
    var hotel = hotels.findBySlugAndActiveTrue(slug).orElseThrow(() -> notFound());
    if (subs.trialEnded(hotel.getId()))
      throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "This restaurant is not taking online orders right now.");
    var table = tables.findByCodeAndTenantId(code, hotel.getId()).orElseThrow(() -> notFound());
    var existing = orders.findByTenantIdAndRequestKey(hotel.getId(), in.getRequestKey());
    if (existing.isPresent()) return OrderView.of(existing.get());
    var order = new CustomerOrder();
    order.setTenantId(hotel.getId());
    order.setRequestKey(in.getRequestKey());
    order.setTableNumber(table.getNumber());
    var total = BigDecimal.ZERO;
    for (var line : in.getLines()) {
      var m = menu.findByIdAndTenantId(line.getItemId(), hotel.getId()).filter(MenuItem::isAvailable)
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item not available"));
      var item = new OrderItem();
      item.setOrder(order);
      item.setName(m.getName());
      item.setUnitPrice(m.getPrice());
      item.setQuantity(line.getQuantity());
      item.setNote(line.getNote());
      order.getItems().add(item);
      total = total.add(m.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
    }
    order.setTotal(total);
    return publish(orders.saveAndFlush(order));
  }

  public OrderView move(UUID tenant, UUID id, StatusIn in) {
    var order = orders.findByIdAndTenantId(id, tenant).orElseThrow(() -> notFound());
    if (!order.getStatus().canBecome(in.getStatus()))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid status change");
    if ((in.getStatus() == OrderStatus.CANCELLED || in.getStatus() == OrderStatus.REJECTED)
        && (in.getReason() == null || in.getReason().isBlank()))
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reason required");
    order.setStatus(in.getStatus());
    order.setStatusReason(in.getReason());
    return publish(order);
  }

  @Transactional(readOnly = true)
  public OrderView track(UUID id) { return orders.findById(id).map(OrderView::of).orElseThrow(() -> notFound()); }

  @Transactional(readOnly = true)
  public List<OrderView> queue(UUID tenant) {
    var active = List.of(OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.PREPARING, OrderStatus.READY);
    return orders.findByTenantIdAndStatusInOrderByCreatedAtAsc(tenant, active).stream().map(OrderView::of).toList();
  }

  private OrderView publish(CustomerOrder o) {
    var view = OrderView.of(o);
    events.publishEvent(view);
    return view;
  }
  private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }
}
