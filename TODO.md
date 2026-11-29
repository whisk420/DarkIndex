# TODO

Open ideas and their plans. Owned by the developer: Claude adds ideas here and only implements them when asked.
Bugs are fixed on the fly, not listed here. When an item is done, move it to the Done log as one line and record
any lasting facts in CLAUDE.md or docs/game.md.

Rebuilt on 2026-11-22 from the open items recorded in the docs and code (the earlier list was never saved).

## Open
- **Siphon candidates (dashboard filter).** Lists active earners that don't carry your Siphon yet, best first: the playbook's "don't waste a Siphon on a dead account", done for you.
  - Plan: a third dashboard switch next to Good Spam / Recon. Candidates = unmasked, concrete-IP records with own-log steal history (`getEstimatedIncome` gives a rate or a single amount) whose IP is not in `SiphonTracker.getKnownSiphons()`. Sort by estimated income, then lowest Firewall; respect the Good Spam FW slider (≤ your effective Bypasser). Card shows the income chip as today. Caveats: the tracker only knows siphons you've scrolled past on SIPHON EARNINGS, and a target that scrambled its IP shows up as a candidate again. Test: real own-log fixture + a known-siphon map → only the unsiphoned earners, in order.
- **Income tier on each card, relative to your own income.** High earner / something / zero, measured against your current Spam rate so the tiers move up with you (5k is a lot now and a few minutes at max Spam). Mirrors the developer's 3-colour tags in the game.
  - Plan: store your Spam rate from the Apps page's SPAM row (`876/hr`, also on the Spam/Siphon earnings pages; today `OwnAppsParser` doesn't keep it) in the profile. Tier from the target's own-log steals (`getEstimatedIncome`'s rate, else its latest single steal): **high** = a steal worth ≥ 1 hour of your Spam, **something** = ≥ ~5 minutes, **zero** = no steal or below that. Thresholds as constants first, a setting only if needed. Chip on the card + a filter. With no stored Spam rate, show no tier. Test: real own-log fixture at two Spam rates → the same target changes tier.
- **Recon only walks targets on your Processes list** (developer, 2026-11-29: walking all 4,000+ records is useless, only the ones you've actually hacked can be opened).
  - Plan: keep a small `process_ips.json` in `filesDir` (IP → last time seen on your own Processes screen), filled by `processProcessScreen` from every scrape (the list is long, 201 tasks in Raw Dump #336, so each scroll position adds its IPs). `getNextTargetForAdvancedTargeting` only offers `needsAdvancedTargeting` records whose IP was seen there in the last few days (a constant, e.g. 3 days; bypass access doesn't last forever); Recon 🗑 also drops the IP from the set. No `TargetRecord` field, so no migration. Empty set: the toolbar says "Scrape your Processes list first" instead of walking the whole DB. Test: the real Processes fixtures (#166, #202, #336) feed the set; Recon offers only those IPs, oldest-validated first.
- **Overnight queue planner (blocked on Q-04 bypass/crack timings).** "I'm away N hours": picks higher-level targets whose bypass (and crack) should finish in time, ranked by odds × what the target is worth (income history, software above yours).
  - Plan: needs a duration model by Bypasser vs Firewall level and device (one reading set so far, Raw Dumps #241ff, crew CPU L3 included). Then `GameFormulas.bypassMinutes(bypasser, firewall, device)` + the existing odds; a dashboard sort or a KB calculator. Collect first: bypass and crack times at several gaps and devices.
- **XP planner calculator (KB, Leveling).** Inputs: current level and XP (default from the profile), crypto to spend. Lists what to buy in order of XP per crypto, using the stored locked unlocks first (smallest jump first), then the next device, then Store software/Keygen, networks, botnets, and says how far it gets you toward the next level.
  - Plan: keep `OwnAppsParser`'s `lockedLevels`/`lockedPrices` in the profile (today they're parsed and dropped; replaced on every Apps scrape so installs drop out). Add `GameFormulas.xpPerCrypto` helpers from `softwareXp`, `keygenFee`, `DEVICE_PRICES`/`NETWORK_PRICES` and the botnet tiers; a `KbCalculators.XP_PLAN` spec; a real-data test from the R4 readings (Raw Dumps #289–#328).

## Done
- 2026-11-29: New app layout (developer-approved mockup): bottom bar with Targets (view chips instead of switches), Run (Marathon/Validate/Recon cards instead of the FABs), Siphons, KB; ⚙ Data & Settings page replaces the ⋮ menu, Settings and the Raw Dumps button. Same actions, new homes.
- 2026-11-28: MainActivity 706 → 414 lines (`DashboardDataActions`, `PermissionOnboarding`) and OverlayService 627 → 373 (`QueueToolbars`); no behaviour change except the Recon toolbar now closes with the service.
- 2026-11-28: Your own log keeps the profile current: Keygen purchases and device/network upgrades, forward only unless the reboot lines are on screen (Raw Dumps #121, #144).
- 2026-11-28: Dropped (developer): Spam tracker, unknown-hardware fallbacks (every name in 679 targets parses), the Downloads-backup switch.
- 2026-11-27: The Scan screen stores every unmasked row (FW, and ENC when shown), Raw Dumps #24 and #153.
- 2026-11-24: B12 fixed: the Bypass screen no longer stores the Apex `(+3)` (Raw Dump #30), so it isn't counted twice.
- 2026-11-24: Your own Apps page feeds your installed software levels (`OwnAppsParser`, Raw Dump #29), also read from the Spam/Siphon earnings pages.
- 2026-11-24: Privacy hardening: HackEx 2 only (`ScrapeGate`), no screen text in Logcat, cloud backup off, `SECURITY.md`, `PrivacyGuardTest`, release APK permission check + provenance attestation.
- 2026-11-22: Database moved to `targets.json`, immutable records, repository split (scrape thread 28 ms → 5 ms).
- 2026-11-22: CLAUDE.md split into CLAUDE.md, docs/game.md and docs/history.md; GEMINI.md retired.
