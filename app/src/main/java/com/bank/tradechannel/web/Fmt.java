package com.bank.tradechannel.web;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Formatting for templates ({@code ${@fmt.time(...)}}); times are shown in UTC. */
@Component("fmt")
public class Fmt {
  private static final DateTimeFormatter TIME =
      DateTimeFormatter.ofPattern("d MMM yyyy HH:mm 'UTC'", Locale.ENGLISH).withZone(ZoneOffset.UTC);

  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

  public String date(LocalDate date) {
    return DATE.format(date);
  }

  public String time(Instant instant) {
    return TIME.format(instant);
  }

  public String time(Optional<Instant> instant) {
    return instant.map(this::time).orElse("");
  }

  public String amount(String currency, BigDecimal amount) {
    return currency + " " + amount.toPlainString();
  }

  public String amount(String currency, Optional<BigDecimal> amount) {
    return amount.map(a -> amount(currency, a)).orElse("");
  }

  public String text(Optional<String> value) {
    return value.orElse("");
  }
}
