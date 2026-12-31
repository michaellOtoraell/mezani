package com.ottech.mezani.shared.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.config.annotation.*;

@Configuration @EnableWebSocketMessageBroker @RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
  private final JwtDecoder decoder;

  public void registerStompEndpoints(StompEndpointRegistry r) { r.addEndpoint("/ws"); }
  public void configureMessageBroker(MessageBrokerRegistry r) { r.enableSimpleBroker("/topic"); }

  public void configureClientInboundChannel(ChannelRegistration reg) {
    reg.interceptors(new ChannelInterceptor() {
      public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var h = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (h.getCommand() == StompCommand.CONNECT) {
          var auth = h.getFirstNativeHeader("Authorization");
          if (auth != null) h.setUser(new JwtAuthenticationToken(decoder.decode(auth.replace("Bearer ", ""))));
        }
        if (h.getCommand() == StompCommand.SEND) throw new AccessDeniedException("Publishing not allowed");
        if (h.getCommand() == StompCommand.SUBSCRIBE) {
          var d = String.valueOf(h.getDestination());
          boolean guest = d.matches("/topic/orders/[0-9a-f-]{36}");
          boolean staff = h.getUser() instanceof JwtAuthenticationToken t
              && d.equals("/topic/kitchen/" + t.getToken().getClaimAsString("tenant"));
          if (!guest && !staff) throw new AccessDeniedException("Not allowed");
        }
        return message;
      }
    });
  }
}
