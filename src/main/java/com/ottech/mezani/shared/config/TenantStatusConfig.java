package com.ottech.mezani.shared.config;

import com.ottech.mezani.hotel.service.SubscriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ottech.mezani.hotel.model.Hotel;
import com.ottech.mezani.hotel.repository.HotelRepository;
import jakarta.servlet.http.*;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

// Blocks suspended hotels even while their sign-in token is still valid.
@Configuration @RequiredArgsConstructor
public class TenantStatusConfig implements WebMvcConfigurer {
  private final HotelRepository hotels;
  private final SubscriptionService subs;

  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new HandlerInterceptor() {
      public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if (req.getUserPrincipal() instanceof JwtAuthenticationToken t
            && !hotels.findById(UUID.fromString(t.getToken().getClaimAsString("tenant"))).map(Hotel::isActive).orElse(false)) {
          res.sendError(403);
          return false;
        }
        if (req.getUserPrincipal() instanceof JwtAuthenticationToken t && !"GET".equals(req.getMethod())
            && subs.trialEnded(UUID.fromString(t.getToken().getClaimAsString("tenant"))))
          throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Your free trial has ended. Please pay to continue.");
        return true;
      }
    }).addPathPatterns("/api/admin/**", "/api/kitchen/**");
  }
}
