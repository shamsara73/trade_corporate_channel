# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Corporate customers' trade and treasury staff** (primary). Each company has three roles: **makers** prepare trade requests, **checkers** approve them within their amount limits, and a **company administrator** manages users, roles and limits. They work at a desk, under deadlines set by shipments and payments, often handling several transactions a day, and they need to know at any moment what is with the bank and what the bank decided.
- **The bank's relationship managers** (confirmed 2026-11-30). They view their customers' transactions in the channel to follow up and advise. They do not submit instructions for the customer. Not built yet; it needs its own entitlements (task T7).
- The bank's trade operations team does not use the channel. They work in Finastra Trade Innovation (TI) and complete or refuse what the channel sends.

## Product Purpose

The Trade Corporate Channel lets a company send trade finance instructions (finance, letters of credit, guarantees, collections) straight into the bank's trade system, TI, approve them inside the company first, and follow each one until the bank completes or refuses it. It replaces paper forms, e-mail and phone follow-up. Success: a request reaches TI complete and approved on the first try, and the customer never has to call to ask where it stands.

## Positioning

The channel is connected directly to the bank's own trade system through the FTI Gateway. A request becomes a TI event without re-keying. TI's own references, booked figures, the trade desk's comments and the bank's advices come back into the channel as soon as the trade desk completes or refuses the event. Status is TI's decision, not a guess.

## Operating Context

- A **transaction** is one TI master (for example one finance). It has **events**: the first creates it (`CREATE`), later ones change it (`REPAY`, and amend, claim and so on for other products). Only one event per transaction can be with the bank at a time.
- An event travels through four steps: saved in the channel → sent to the bank → received by the bank (TI's immediate reply) → completed or refused (TI's outward message once a trade service officer acts).
- Customers quote the bank's reference when they call the trade service desk.
- The bank's trade desk works business hours; customers may send at any time.

## Capabilities and Constraints

- **Live today:** Finance Standalone (request finance, repay in parts or in full, follow each event, download the bank's advices), a dashboard, all transactions, and a public landing page with sign-in.
- **Planned, in this order of the functional specification:** Import LC, guarantees issued, collections, export LC, then other products. Their pages exist and say so; they show no sample data.
- **Not yet built:** maker/checker approvals, real sign-in with company ID and second factor (T7), relationship-manager access, enquiry before a re-send.
- **Technical constraints:** server-rendered Thymeleaf in one Spring Boot app; strict content security policy (`'self'` only), so no inline styles or scripts and no third-party assets at runtime; pages must work with scripting off; SQL Server.
- **Terminology:** "transaction", "event", "with the bank", "completed by the bank", "refused by the bank", "your reference", "bank's reference". Message codes (`TFFINNEW` and others) never appear to customers.
- **Languages:** Bahasa Indonesia and English, switchable (confirmed 2026-11-30). Texts live in `messages*.properties`; the Indonesian file is not written yet.

## Brand Commitments

- Name: **Trade Corporate Channel**.
- The approved design (2026-11-30) takes its inspiration from the bank's corporate website. The bank's name, logo, campaign photography, contact details and legal text are **placeholders** (`[BANK LOGO]`, `[PHONE NUMBER]` …) until the bank supplies them. Do not recreate or approximate the bank's logo or trademarks.
- Voice: plain and calm. Say what happened and what to do next ("Send to the bank", "Another request on this finance is with the bank"). Every status has a word as well as a colour.

## Evidence on Hand

- Real message exchanges with the bank's TI test environment (anonymised): `docs/samples/` and `docs/reference/working-samples.md`.
- The approved UI mockups: the "TCC UI Mockups" design canvas (private to the project owner) and `docs/architecture/ui-design.md`.
- **Absent, so never fabricate:** customer names or logos, testimonials, usage figures, service-level promises, fees or rates, contact details, regulatory statements. Sample data in mockups must be labelled as such, and the real app shows none.

## Product Principles

1. **Status is the product.** At any moment the customer can see what is with the bank, what the bank decided, and why.
2. **Nothing reaches the bank unapproved or incomplete.** Check fields as they are typed, and keep approval inside the company, before sending.
3. **One source of truth.** Figures and references shown are TI's once TI has spoken; the channel never invents or estimates them.
4. **Explain every "no".** When an action is not possible, the page says why and what will make it possible.
5. **Plain language for the trade desk's customers.** Use their words, never system codes.

## Accessibility & Inclusion

- **WCAG 2.1 AA** (confirmed 2026-11-30): text contrast at least 4.5:1, full keyboard use, screen-reader labels, usable at 200% zoom and on a phone.
- Status never relies on colour alone.
- Bilingual: every text must fit both Indonesian and English, which often runs longer.
