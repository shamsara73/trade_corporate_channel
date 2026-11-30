package com.bank.tradechannel.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Spring Security sends sign-in failures and sign-outs here; it is the landing page with a notice. */
@Controller
class LoginController {
  @GetMapping("/login")
  String login() {
    return "landing";
  }
}
