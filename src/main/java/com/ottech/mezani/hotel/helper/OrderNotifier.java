package com.ottech.mezani.hotel.helper;

import com.ottech.mezani.hotel.dto.OrderView;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component @RequiredArgsConstructor
public class OrderNotifier {
  private final SimpMessagingTemplate socket;

  @TransactionalEventListener
  public void broadcast(OrderView v) {
    socket.convertAndSend("/topic/kitchen/" + v.getTenantId(), v);
    socket.convertAndSend("/topic/orders/" + v.getId(), v);
  }
}
