package com.bank.tradechannel.web.txn;

import com.bank.tradechannel.domain.finance.FsaService.EventView;
import com.bank.tradechannel.domain.txn.EventStatus;
import com.bank.tradechannel.domain.txn.OutboxEntry;
import com.bank.tradechannel.domain.txn.TradeEvent;
import com.bank.tradechannel.web.Statuses;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

/**
 * One event as its card on the transaction page shows it: the status pill and the progress steps
 * Saved, Sent to the bank, Received by the bank, Completed (or where it stopped, in red).
 */
record EventCard(EventView view, String statusKey, String tone, List<Step> steps) {

  /**
   * A completed event folds into one summary line: the page reads like a statement, history on
   * request. Events still with the bank, refused or failed stay open with their steps.
   */
  public boolean folded() {
    return view.event().status() == EventStatus.COMPLETED;
  }

  /** A progress step: a message key, when it happened, and its look (done, now, fail or todo). */
  record Step(String key, Optional<Instant> at, String cls) {}

  static EventCard of(EventView view) {
    TradeEvent e = view.event();
    EventStatus st = e.status();
    Optional<OutboxEntry> delivery = view.delivery();
    Optional<Instant> sentAt = delivery.flatMap(OutboxEntry::sentAt);
    Optional<Instant> repliedAt = delivery.flatMap(OutboxEntry::repliedAt);
    boolean sent =
        sentAt.isPresent()
            || EnumSet.of(EventStatus.SENT, EventStatus.RECEIVED, EventStatus.COMPLETED, EventStatus.REJECTED)
                .contains(st);
    boolean received =
        EnumSet.of(EventStatus.RECEIVED, EventStatus.COMPLETED, EventStatus.REJECTED).contains(st)
            || delivery.flatMap(OutboxEntry::replyStatus).map("SUCCEEDED"::equals).orElse(false);

    List<Step> steps = new ArrayList<>();
    steps.add(new Step("step.saved", Optional.of(e.createdAt()), "done"));
    if (!sent) {
      steps.add(st == EventStatus.FAILED
          ? new Step("step.notDelivered", Optional.of(e.updatedAt()), "fail")
          : new Step("step.sent", Optional.empty(), "now"));
      if (st != EventStatus.FAILED) {
        steps.add(new Step("step.received", Optional.empty(), ""));
        steps.add(new Step("step.completed", Optional.empty(), ""));
      }
      return new EventCard(view, "txn.eventStatus." + st.name(), Statuses.tone(st), steps);
    }
    steps.add(new Step("step.sent", sentAt, "done"));
    if (!received) {
      steps.add(st == EventStatus.FAILED
          ? new Step("step.notAccepted", repliedAt.or(() -> Optional.of(e.updatedAt())), "fail")
          : new Step("step.received", Optional.empty(), "now"));
      if (st != EventStatus.FAILED) {
        steps.add(new Step("step.completed", Optional.empty(), ""));
      }
      return new EventCard(view, "txn.eventStatus." + st.name(), Statuses.tone(st), steps);
    }
    steps.add(new Step("step.received", repliedAt, "done"));
    if (st == EventStatus.COMPLETED) {
      steps.add(new Step("step.completed", e.completedAt(), "done"));
    } else if (st == EventStatus.REJECTED) {
      steps.add(new Step("step.refused", e.completedAt(), "fail"));
    } else {
      steps.add(new Step("step.completed", Optional.empty(), "now"));
    }
    return new EventCard(view, "txn.eventStatus." + st.name(), Statuses.tone(st), steps);
  }
}
