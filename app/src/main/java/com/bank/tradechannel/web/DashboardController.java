package com.bank.tradechannel.web;

import com.bank.tradechannel.domain.finance.FsaService;
import com.bank.tradechannel.domain.finance.FsaService.TxnSummary;
import com.bank.tradechannel.domain.txn.EventStatus;
import com.bank.tradechannel.domain.txn.TradeEvent;
import com.bank.tradechannel.domain.txn.TxnStatus;
import com.bank.tradechannel.web.Statuses.Row;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** What needs the customer today and where their requests stand with the bank. */
@Controller
class DashboardController {
  static final int RECENT = 5;

  private final FsaService service;
  private final CustomerProperties customer;

  DashboardController(FsaService service, CustomerProperties customer) {
    this.service = service;
    this.customer = customer;
  }

  /** A decision of the bank on one event, for the "From the bank" list. */
  public record BankNews(Row row, TradeEvent event, String statusKey, String tone) {}

  @GetMapping("/dashboard")
  String dashboard(Model model) {
    List<TxnSummary> all = service.summaries(customer.toCustomer());
    model.addAttribute("withBank", all.stream().filter(TxnSummary::withBank).count());
    model.addAttribute("live", count(all, TxnStatus.LIVE));
    model.addAttribute("repaid", count(all, TxnStatus.REPAID));
    model.addAttribute(
        "refused",
        all.stream()
            .filter(s -> s.txn().status() == TxnStatus.REJECTED || s.txn().status() == TxnStatus.FAILED)
            .count());
    model.addAttribute("rows", Statuses.rows(all.stream().limit(RECENT).toList()));
    model.addAttribute(
        "news",
        all.stream()
            .filter(s -> s.latest().isPresent())
            .map(s -> news(s, s.latest().get()))
            .sorted(Comparator.comparing((BankNews n) -> n.event().updatedAt()).reversed())
            .limit(RECENT)
            .toList());
    return "dashboard";
  }

  private static long count(List<TxnSummary> all, TxnStatus status) {
    return all.stream().filter(s -> !s.withBank() && s.txn().status() == status).count();
  }

  private static BankNews news(TxnSummary s, TradeEvent e) {
    EventStatus st = e.status();
    return new BankNews(Statuses.row(s), e, "txn.eventStatus." + st.name(), Statuses.tone(st));
  }

}
