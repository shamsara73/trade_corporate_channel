package com.bank.tradechannel.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/** Formatting for templates ({@code ${@fmt.time(...)}}): local time, grouped amounts. */
@Component("fmt")
public class Fmt {
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

  private final DateTimeFormatter time;

  public Fmt(WebProperties web) {
    this.time = DateTimeFormatter.ofPattern("d MMM yyyy HH:mm z", Locale.ENGLISH).withZone(web.timeZone());
  }

  public String date(LocalDate date) {
    return DATE.format(date);
  }

  /** In the customer's time zone with its name, for example "30 Nov 2026 17:12 WIB". */
  public String time(Instant instant) {
    return time.format(instant);
  }

  public String time(Optional<Instant> instant) {
    return instant.map(this::time).orElse("");
  }

  /**
   * Grouped as the page's language writes numbers: USD 25,000.00 in English, USD 25.000,00 in
   * Indonesian. The decimals are the amount's own (the currency's), never rounded.
   */
  public String amount(String currency, BigDecimal amount) {
    NumberFormat format = NumberFormat.getNumberInstance(LocaleContextHolder.getLocale());
    format.setMinimumFractionDigits(Math.max(amount.scale(), 0));
    format.setMaximumFractionDigits(Math.max(amount.scale(), 0));
    format.setRoundingMode(RoundingMode.UNNECESSARY);
    return currency + " " + format.format(amount);
  }

  public String amount(String currency, Optional<BigDecimal> amount) {
    return amount.map(a -> amount(currency, a)).orElse("");
  }

  public String text(Optional<String> value) {
    return value.orElse("");
  }
}
