# TODO

Open ideas and their plans. Owned by the developer: Claude adds ideas here and only implements them when asked.
Bugs are fixed on the fly, not listed here. When an item is done, move it to the Done log as one line and record
any lasting facts in CLAUDE.md or docs/game.md.

Rebuilt on 2026-11-22 from the open items recorded in the docs and code (the earlier list was never saved).

## Open
- **XP planner calculator (KB, Leveling).** Inputs: current level and XP (default from the profile), crypto to spend. Lists what to buy in order of XP per crypto, using the stored locked unlocks first (smallest jump first), then the next device, then Store software/Keygen, networks, botnets, and says how far it gets you toward the next level.
  - Plan: keep `OwnAppsParser`'s `lockedLevels`/`lockedPrices` in the profile (today they're parsed and dropped; replaced on every Apps scrape so installs drop out). Add `GameFormulas.xpPerCrypto` helpers from `softwareXp`, `keygenFee`, `DEVICE_PRICES`/`NETWORK_PRICES` and the botnet tiers; a `KbCalculators.XP_PLAN` spec; a real-data test from the R4 readings (Raw Dumps #289–#328).

## Done
- 2026-11-28: MainActivity 706 → 414 lines (`DashboardDataActions`, `PermissionOnboarding`) and OverlayService 627 → 373 (`QueueToolbars`); no behaviour change except the Recon toolbar now closes with the service.
- 2026-11-28: Your own log keeps the profile current: Keygen purchases and device/network upgrades, forward only unless the reboot lines are on screen (Raw Dumps #121, #144).
- 2026-11-28: Dropped (developer): Spam tracker, unknown-hardware fallbacks (every name in 679 targets parses), the Downloads-backup switch.
- 2026-11-27: The Scan screen stores every unmasked row (FW, and ENC when shown), Raw Dumps #24 and #153.
- 2026-11-24: B12 fixed: the Bypass screen no longer stores the Apex `(+3)` (Raw Dump #30), so it isn't counted twice.
- 2026-11-24: Your own Apps page feeds your installed software levels (`OwnAppsParser`, Raw Dump #29), also read from the Spam/Siphon earnings pages.
- 2026-11-24: Privacy hardening: HackEx 2 only (`ScrapeGate`), no screen text in Logcat, cloud backup off, `SECURITY.md`, `PrivacyGuardTest`, release APK permission check + provenance attestation.
- 2026-11-22: Database moved to `targets.json`, immutable records, repository split (scrape thread 28 ms → 5 ms).
- 2026-11-22: CLAUDE.md split into CLAUDE.md, docs/game.md and docs/history.md; GEMINI.md retired.
