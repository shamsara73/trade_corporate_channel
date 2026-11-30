package com.bank.tradechannel.web;

import com.bank.tradechannel.domain.finance.FsaService.TxnSummary;
import com.bank.tradechannel.domain.txn.EventStatus;
import com.bank.tradechannel.domain.txn.TradeTxn;
import com.bank.tradechannel.domain.txn.TxnStatus;
import java.util.List;

/**
 * How statuses look on the pages: a message key and a pill colour (ok, wait, bank, bad, grey). A
 * transaction with an event at the bank shows "With the bank" whatever its own status.
 */
public final class Statuses {
  private Statuses() {}

  /** A transaction as a row of a list. */
  public record Row(TradeTxn txn, boolean withBank, String statusKey, String tone) {}

  public static Row row(TxnSummary s) {
    if (s.withBank()) {
      return new Row(s.txn(), true, "txn.status.WITH_BANK", "bank");
    }
    return new Row(s.txn(), false, "txn.status." + s.txn().status().name(), tone(s.txn().status()));
  }

  public static List<Row> rows(List<TxnSummary> summaries) {
    return summaries.stream().map(Statuses::row).toList();
  }

  public static String tone(TxnStatus status) {
    switch (status) {
      case LIVE:
        return "ok";
      case REJECTED:
      case FAILED:
        return "bad";
      case PENDING:
        return "bank";
      default:
        return "grey";
    }
  }

  public static String tone(EventStatus status) {
    switch (status) {
      case COMPLETED:
        return "ok";
      case REJECTED:
      case FAILED:
        return "bad";
      default:
        return "bank";
    }
  }
}
