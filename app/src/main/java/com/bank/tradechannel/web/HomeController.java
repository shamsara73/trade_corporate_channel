package com.bank.tradechannel.web;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** The public landing page with sign-in; a signed-in user goes straight to the dashboard. */
@Controller
class HomeController {

  @GetMapping("/")
  String home(Authentication authentication) {
    boolean signedIn =
        authentication != null
            && authentication.isAuthenticated()
            && !(authentication instanceof AnonymousAuthenticationToken);
    return signedIn ? "redirect:/dashboard" : "landing";
  }
}
