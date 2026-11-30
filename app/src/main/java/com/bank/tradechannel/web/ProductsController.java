package com.bank.tradechannel.web;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/** Home pages of the products that are not in the channel yet: what they will offer, nothing more. */
@Controller
class ProductsController {
  static final Set<String> PLANNED = Set.of("import-lc", "guarantees", "export-lc", "collections");

  @GetMapping("/products/{code}")
  String planned(@PathVariable String code, Model model) {
    if (!PLANNED.contains(code)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    model.addAttribute("code", code);
    return "products/planned";
  }
}
