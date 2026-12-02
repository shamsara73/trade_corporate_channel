package com.bank.tradechannel.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** The pages of the approved design render, in the app shell, within the content security policy. */
@SpringBootTest
@AutoConfigureMockMvc
class PagesTest {
  @Autowired MockMvc mvc;

  /** A script element without src: the CSP would block it. Scripts loaded from 'self' are fine. */
  static final String INLINE_SCRIPT = "<script(?![^>]*\\bsrc=)";

  static final List<String> SIGNED_IN_PAGES =
      List.of("/dashboard", "/finance", "/finance?status=LIVE", "/finance/new", "/transactions",
          "/products/import-lc", "/products/guarantees", "/products/export-lc", "/products/collections");

  @Test
  void everyPageHasTheMenuAndNoInlineStyle() throws Exception {
    for (String page : SIGNED_IN_PAGES) {
      String html =
          mvc.perform(get(page).with(user("demo")))
              .andExpect(status().isOk())
              .andReturn()
              .getResponse()
              .getContentAsString();
      assertThat(html).as(page).contains("class=\"menu\"").contains("POC TEST CUSTOMER");
      // The CSP has no 'unsafe-inline': an inline style or script would be blocked by the browser.
      assertThat(html).as(page).doesNotContain(" style=\"").doesNotContainPattern(INLINE_SCRIPT);
    }
    String landing = mvc.perform(get("/")).andReturn().getResponse().getContentAsString();
    assertThat(landing).doesNotContain(" style=\"").doesNotContainPattern(INLINE_SCRIPT);
  }

  @Test
  void theMenuMarksTheCurrentPage() throws Exception {
    mvc.perform(get("/finance").with(user("demo")))
        .andExpect(content().string(containsString("href=\"/finance\" aria-current=\"page\" class=\"on\">Trade finance")));
  }

  @Test
  void plannedProductsSaySoAndUnknownOnesAreNotFound() throws Exception {
    mvc.perform(get("/products/import-lc").with(user("demo")))
        .andExpect(content().string(containsString("not available in the channel yet")));
    mvc.perform(get("/products/nonsense").with(user("demo"))).andExpect(status().isNotFound());
  }

  @Test
  void theFontsAreServedByTheApp() throws Exception {
    mvc.perform(get("/fonts/poppins-latin-400-normal.woff2")).andExpect(status().isOk());
  }
}
