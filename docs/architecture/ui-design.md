# UI design

> Part of the [architecture](README.md). Approved mockup (2026-11-30): the "TCC UI Mockups" canvas (claude.ai artifact, private to the project owner; ask for access). Built in task P3.

**Style:** yellow `#FFC72C` bars and active items, charcoal `#2B2B2B` text and menu, `#3A3A3A` buttons, light grey `#F4F4F4` page. Type: Poppins; IBM Plex Mono for references and amounts. Inspired by the bank's corporate site; the bank's name, logo and campaign photo are placeholders (`[BANK LOGO]` …) until the bank supplies them. Text on yellow is always charcoal. Status always has a word as well as a colour.

**How it is built:** server-rendered Thymeleaf, one stylesheet (`static/css/app.css`, tokens at the top), fonts served by the app (`static/fonts/`, SIL Open Font License). No inline styles or scripts: the content security policy forbids them, and `PagesTest` fails if a page has one.

| Page | Path | Template |
|---|---|---|
| Landing and sign-in (public) | `/`, `/login` | `landing.html` |
| Dashboard | `/dashboard` | `dashboard.html` |
| Trade finance home, status tabs | `/finance?status=` | `finance/home.html` |
| Request finance (CREATE) | `/finance/new` | `finance/new.html` |
| Transaction with its events | `/transactions/{id}` | `transactions/detail.html` |
| Repay (REPAY) | `/transactions/{id}/repay` | `transactions/repay.html` |
| All transactions | `/transactions` | `transactions/list.html` (its table is shared) |
| Planned products | `/products/{import-lc,guarantees,export-lc,collections}` | `products/planned.html` |

Shared parts are in `fragments/layout.html`: the head, the menu (`menu('finance')` marks the current item) and the account area of the top bar.

**Not yet:** approvals (the menu shows "soon"), a collapsible menu on phones (it stacks above the content), the company ID on sign-in (needs real sign-in, T7), Bahasa Indonesia texts.
