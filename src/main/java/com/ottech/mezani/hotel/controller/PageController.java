package com.ottech.mezani.hotel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
  @GetMapping("/h/{slug}/t/{code}")
  public String table() { return "forward:/menu.html"; }
}
