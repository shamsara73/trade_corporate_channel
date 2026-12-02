package com.bank.tradechannel.web;

import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings under {@code channel.web}.
 *
 * @param timeZone the zone times are shown in (default Asia/Jakarta, shown as WIB)
 * @param environmentLabel shown in the page header so testers never mistake a test system for
 *     production, for example "Development" or "UAT"
 */
@ConfigurationProperties("channel.web")
public record WebProperties(String environmentLabel, ZoneId timeZone) {

  public WebProperties {
    environmentLabel = environmentLabel == null ? "" : environmentLabel;
    // Customers are in Indonesia; times are shown in their zone, never in UTC.
    timeZone = timeZone == null ? ZoneId.of("Asia/Jakarta") : timeZone;
  }
}
