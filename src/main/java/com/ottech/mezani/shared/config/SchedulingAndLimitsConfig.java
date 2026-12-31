package com.ottech.mezani.shared.config;

import jakarta.servlet.http.*;
import java.util.concurrent.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

// Runs scheduled jobs and limits sign-in and ordering to 20 requests per minute per address.
@Configuration @EnableScheduling
public class SchedulingAndLimitsConfig implements WebMvcConfigurer {
  private final ConcurrentHashMap<String, Integer> hits = new ConcurrentHashMap<>();
  private volatile long minute;

  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(new HandlerInterceptor() {
      public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if (!"POST".equals(req.getMethod())) return true;
        long now = System.currentTimeMillis() / 60_000;
        if (now != minute) { minute = now; hits.clear(); }
        if (hits.merge(req.getRemoteAddr(), 1, Integer::sum) <= 20) return true;
        res.sendError(429);
        return false;
      }
    }).addPathPatterns("/api/auth/**", "/api/public/**");
  }
}
