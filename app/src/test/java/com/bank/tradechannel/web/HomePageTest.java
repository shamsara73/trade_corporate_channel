package com.bank.tradechannel.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** The public landing page and the shell: sign-in, escaping, CSRF, security headers. */
@SpringBootTest(properties = "channel.web.environment-label=<script>alert(1)</script>")
@AutoConfigureMockMvc
class HomePageTest {

  @Autowired MockMvc mvc;

  @Test
  void rendersTheLandingPageWithSignIn() throws Exception {
    mvc.perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Welcome to your trade desk.")))
        .andExpect(content().string(containsString("action=\"/login\"")))
        .andExpect(content().string(containsString("Trade Corporate Channel")));
  }

  @Test
  void aSignedInUserGoesToTheDashboard() throws Exception {
    mvc.perform(get("/").with(user("demo"))).andExpect(redirectedUrl("/dashboard"));
  }

  @Test
  void aFailedSignInIsShownOnTheLandingPage() throws Exception {
    mvc.perform(get("/login").param("error", ""))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Wrong user ID or password.")));
  }

  @Test
  void escapesModelValues() throws Exception {
    mvc.perform(get("/dashboard").with(user("demo")))
        .andExpect(content().string(not(containsString("<script>alert(1)</script>"))))
        .andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")));
  }

  @Test
  void formsCarryACsrfToken() throws Exception {
    mvc.perform(get("/")).andExpect(content().string(containsString("name=\"_csrf\"")));
  }

  @Test
  void postWithoutCsrfTokenIsRejected() throws Exception {
    mvc.perform(post("/logout")).andExpect(status().isForbidden());
  }

  @Test
  void sendsAStrictContentSecurityPolicy() throws Exception {
    mvc.perform(get("/"))
        .andExpect(
            header().string("Content-Security-Policy", SecurityConfig.CONTENT_SECURITY_POLICY))
        .andExpect(header().string("X-Content-Type-Options", "nosniff"));
  }

  @Test
  void otherPagesNeedAuthentication() throws Exception {
    mvc.perform(get("/transactions")).andExpect(redirectedUrlPattern("**/login"));
  }

  @Test
  void healthIsPublic() throws Exception {
    mvc.perform(get("/actuator/health")).andExpect(status().isOk());
  }
}
