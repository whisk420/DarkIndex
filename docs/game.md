# HackEx 2: game knowledge

What DarkIndex knows about the game itself: mechanics, measured numbers, formulas, and what each screen's text looks like. Moved out of CLAUDE.md on 2026-11-22 (CLAUDE.md covers the app and how to work on it).

Code and its tests beat this file for app behaviour; data verified in-game beats both. When the developer confirms or measures something new, record it here.

---

## 1. Source reliability (what to trust)

| Source | Trust | Notes |
|---|---|---|
| Code + passing tests | Highest for app behaviour | |
| Formulas verified against real numbers (§3) | High | Store price and score formulas matched to the crypto |
| hackex.net/guide | Medium | Dev-published, mostly right, but the user says it can mislead, and it contradicts itself in places (Siphon flows, AV scan times). Read in full and exactly on 2026-11-21 (the `DarkIndex` cloud environment allows hackex.net); the guide's numbers now live in `KnowledgeBaseContent`/`GameFormulas`; `docs/knowledge-base-prep.md` is the developer's review tracker |

---

## 2. How the game works (domain model)

### Core loop
Scan → **bypass Firewall** with Bypasser → **crack Encryptor** with Password Cracker → then any of: steal Hot Wallet crypto, download better software (unlock it with Keygen), or upload viruses (Spam/Siphon/Rootkit). XP comes **only** from spending (upgrades, Keygen unlocks), plus missions and login streaks, never from hacking. Rep comes from hacking.

### Identities on screen
- **IP**: pseudo-IPv4 (e.g. `12.34.56.78`). No octet above 255 has been seen in 786 real targets. `0.0.0.0` / `0.0.*` is your own localhost (AV scans) and must never be stored.
- **Masking**: Proxy Lv1–5 masks the last octet, 6–10 two, 11–15 three, 16–19 all (`xxx.xxx.xxx.xxx`). Lv20+ unlocks Stealth. `[UNKNOWN]` appears for Ghost-loadout players. A victim's Trace may unmask an attacker and append ` [TRACED]`.
- **Own log can show masked targets too** (e.g. `Uploaded Lv20 Spam to xxx.xxx.xxx.xxx`).
- **Wallet**: `hx` + 30 hex = 32 chars. Logs show `hx1a2b...9f0e`, and the app normalises everything to `first6...last4`.
- **Clan tag** `[TAG]` (2–10 chars) shows on the profile. The crew screen shows IPs + `LEADER/OFFICER/MEMBER` only.
- **Crew OPSEC (developer, 2026-11-24):** hacking any member shows the attacker the crew roster with every member's IP, and the crew chat unless the **hacked** member owns Message Encryptor (the Store's E2E item). Each roster IP is masked by that member's **own** Proxy. **Trace never rolls on crew screens**, so a masked roster IP stays masked.

### Software (11 apps)
| App | Role | Base price (= Lv1, verified 2026-11-27) | Notes |
|---|---|---|---|
| Firewall | defence vs Bypass | 800 (×0.85) | Upgrading it invalidates incoming bypass and crack rows. Lv3+ "hardening" blocks Backdoors 3%/lvl above 2, max 90% |
| Password Encryptor | defence vs Crack | 1100 (×0.85) | Upgrading invalidates cracks. Hardening blocks Exploit Kits the same way |
| Antivirus | removes viruses | 1000 (×0.85) | Restores 90% of rep drained. Removal odds use their own table (§3) |
| Proxy | masking / Stealth | 900 (×0.85) | |
| Trace | unmasks proxies | 900 (×0.85) | Defensive roll on every entry, offensive roll at bypass |
| Bypasser | offence vs Firewall | 800 | |
| Password Cracker | offence vs Encryptor | 1100 | |
| Spam | virus, passive income | 1800 | ≤100 Crypto/hr per victim, set at upload by victim level vs Spam level (CLAUDE.md §3.7). Full rate for 21 days, decays to a 10% floor around day 100 |
| Siphon | virus, skims victim's flow | 1600 | **0.75% + 0.25% × level** (Lv1 1%, Lv20 5.75%, 6% from Lv21; measured, Raw Dump #16). Max 700 deployments. Combined cap 30% per victim. No decay. Cold-storage deposits bypass it. Developer (2026-11-24): **only theft is skimmed**, not Spam collections; the guide is wrong here. A small disclaimer stays in the KB |
| Rootkit | virus, debuff | 1400 | Victim's defences −1 (Lv1–2), −2 (Lv3–5), −3 (Lv6+, cap) effective levels for you and your crew (measured 2026-11-22; Lv4–5 by elimination; `GameFormulas.rootkitDebuff`). Only the highest rootkit applies |
| Keygen | device-bound unlocker | 600 | Never downloadable. Key fee is 15% of target-level Store price at jump 1, rising linearly to 50% at a 20+ jump, rounded up (all 8 LOCKED rows of Raw Dump #173 at Lv 3–5, jumps 2–4, and all 9 LOCKED rows of Raw Dump #33 fit; Rootkit 6 → 25 = 44,272 exactly; all 9 LOCKED rows of Raw Dump #289 at Lv 5–8, jumps 1–5, fit too, and all 6 of Raw Dump #343 at Lv 2–14, jumps 1–13 (Proxy 1 → 14 = 8,772 = ceil(39.2% × 22,377)); the wallet history shows the same fees charged (#351: Firewall 5 → 7 1,438, Trace 2 → 7 2,148, Antivirus 5 → 8 2,372). The jump counts from the **installed** level without bonuses: Proxy Lv1 (+5 Ghost) → 5 costs 1,273, the same as Trace Lv1 → 5). Full XP. +5 rep |

- **You choose the upload level of a virus** (any level up to your installed one). Lower uploads faster, so the goal is the **minimum Spam level that hits the 100/hr cap**, not your max level (developer uploads Lv17 Spam with Lv20 installed).
- At most **2 virus slots per victim per attacker** (`+ UPLOAD VIRUS 2 / 2 slots`). Many attackers can infect one device.
- Viruses are locked at their upload level. To upgrade, uninstall and re-upload.
- **Consumables:** Backdoor (instant bypass), Exploit Kit (instant crack), IP Scrambler, System Purge, EMP Pulse, Wallet Shield, Log Lock. In-game descriptions (own Apps page, Raw Dump #33): IP Scrambler "fresh random IP; current active bypasses against you will fail"; System Purge "every virus, no scan; restores 90% of lost reputation"; EMP Pulse "cancels all pending processes against you and blocks new ones for 1 hour; 2 hr cooldown"; Wallet Shield "blocks crypto theft for 24 hours; 48 hr cooldown" (siphons keep skimming, guide); Backdoor / Exploit Kit "targets with Firewall / Encryptor Hardening (Lv.3+) have a chance to block it; consumed on use"; Log Lock "locks your device log for 8 hours; 12 hr cooldown".

### Hardware
- **Device** (CPU) affects your bypass, crack and AV speed, and **as a victim** it scales how long others take to upload to you.
  - Order: `Raider, Raider II, Raider III, Bolt, Bolt II, Bolt III, Nova, Nova II, Nova III, Nova S, Nova X, Nova Ultra`.
  - Guide speed multipliers 1.0, 1.5, 2.25, 3.5, 5, 7, 9, 11, 14, 17, 20, 23 are **your process speed** (bypass/crack/AV). They are **not** upload defence.
  - **Upload defence (developer-confirmed, rigorous):** Raider, Raider II and Raider III upload identically, which gives the 10 defence tiers 0–9 used in code. The guide does not document upload defence.
- **Network** affects your downloads and uploads.
  - Order: `DSL 1.0, Cable 1.5, Cable+ 2.25, 4G LTE 3.5, 5G 5, 5G+ 7, Fiber 9.5, Fiber+ 12, 10G Fiber 15, 10G Fiber+ 18, Quantum Link 21` (multipliers).
- Upload time ≈ `base(target device) / your network boost`. Concurrent processes get slower by +75% per extra process in the same pool (measured 2026-11-27, §4 running processes). **Two separate pools** (developer, 2026-11-22): network (uploads + downloads slow each other) and processor (bypasses + cracks slow each other); a bypass does not slow an upload. The app **deliberately does not** model concurrency, because it can't know how many processes are running. Don't add it.
- **Virus performance penalty:** each active virus *on a device* cuts that device's performance by 1%, capped at 40%. The guide says this applies to the infected player.
- Stored as `TargetRecord.hardware = "<Device> • <Network>"`.

### Prestige ("Reboot Protocol")
- Unlocks at **Level 50**. Resets level, rep, software, crypto, botnet, siphons/rootkits, cracks, processes and IP.
- Keeps R-tier, badges, Credits, OC, inventory, crew and LIFETIME score.
- The home screen shows `R1`.. above `LVL` and `<n> LIFETIME` under SCORE.
- **R1–R5** must use each of 5 loadouts once. **R6+** can mix any device line with any network line.
- Loadouts and perks per the guide:
  - Ghost (Stealth): `[UNKNOWN]` in logs, Trace-immune, last octet hidden in scanners without a Proxy. Proxy counts +5 (vs Trace, and for masking: developer-confirmed 2026-11-27) and lasts 2× (24 h bought → `47h 58m`, Raw Dump #48).
    - **Backdoor exception (developer, Raw Dump #141, 2026-11-27):** on a Ghost device every victim-log line shows `[UNKNOWN]` except the Backdoor one, `Firewall bypassed via backdoor from 78.78.xxx.xxx`, which carries the attacker's IP masked only by their Proxy. Without a Proxy it would show the full IP. The mask there was 2 octets from a Proxy Lv1 (+5): **the Ghost +5 also counts for masking** (Lv6 = 2 octets), not only vs Trace (developer-confirmed 2026-11-27, although the in-game perk text, Raw Dump #146, only mentions Trace). The parser ignores this line (`NO_PATTERN`).
  - Vector (Efficiency): 50% OC discounts and consumable perks.
  - Scythe (Economy): 2× siphon drain, half spam decay. Uploads 50% faster, viruses count +2 vs AV.
  - Cipher (Defense): FW/ENC count +3. 100% Backdoor/Exploit block.
  - Apex (Mastery): Bypasser/Cracker count +3. Scans reveal ENC, downloads 40% faster.
- **Loadout hardware names (guide):** Ghost + **Ghost Link**, Vector + **Contra Band**, Scythe + **Harvest Node**, Cipher + **Void Net**, Apex + **Null Route**.
  - Names seen in real data: `Vector`, `Scythe IV`, `Apex VII` (Store `LVL 7`), `Contra Band III`, `Harvest Node IV/X`, `Null Route IX/X` (Store `LVL 10`).
  - The numeral equals the level, and is the same speed as the standard item at that position.
  - Networks max at tier 11. At max, the Store shows the current item with `MAX TIER` instead of a price.
  - `Dark Routing, Backchannel, Fast Deploy, Deep Link` are not hardware names (they look like perk names). All names now live in `HardwareCatalog` (CLAUDE.md §3.10).

### Economy & progression
- **The developer has the Elite Pass** ($9.99/mo, developer 2026-11-27). Every measurement from their account includes its perks (guide: 10 Cr + 10 OC + 1,000 Crypto daily, more drops, −50% Spam fee, pause any process, doubled login-streak rewards). Don't read their Spam collections, streak rewards or daily Credits/OC as base values.
- **Steal limits (developer, 2026-11-22):** no minimum or maximum per steal (the whole hot wallet can go in one transfer); there seems to be a daily maximum, amount unknown (Q-11).
- **Crypto → Credits (confirmed, Raw Dump #32):** 250 Crypto = 1 Credit, 750 Credits per month, resets on the 1st. Minimum 5 Credits is guide-only; the hot wallet paying first is confirmed for purchases (below).
- **Changing your wallet address** (`regen`) costs 50 Credits (guide); old log lines keep the old address.
- **Purchases and fees take from the hot wallet first** (Raw Dumps #112 → #123: hot 705 → 103 after 607 of unlocks, cold unchanged at 14,241).
- **Gas fee (measured, Raw Dump #31, 10 thefts):** gas = floor(10% of the steal); the victim loses the full amount, the thief receives the rest (e.g. 993 → 99 gas, +894). The "Stole N" log shows **what the victim lost** (developer). That's fine because income is only compared across targets.
- **Cold storage cap** by level: 3,000 (L1), 3,714 (L2, Raw Dump #52), 4,899 (L3, #61), 8,841 (L5, re-confirmed Raw Dump #68), 6,897 (L4, a Lv4 target's wallet, #240), 11,659 (L6, #76), 15,075 (L7, #136), 19,112 (L8, #164; the level-up popup said `COLD STORAGE LIMIT +5,514 Crypto`, but 15,075 + 5,514 = 20,589, not 19,112: unexplained, maybe the popup and the wallet use different numbers, or the device upgrade bought at the same moment matters), (a **target's** wallet page shows their cap too: `1,210 Crypto/ 4,899 max` on a Lv3 target, Raw Dump #100, same as the developer's own Lv3; two Lv2 targets show 3,714 and another Lv3 4,899, #101–#106), 23,789 (L9, #184), 29,124 (L10), 35,134 (L11, #199; the step from L9 to L10 to L11, +5,335 then +6,010, fits the smooth growth, so the guide L10 value looks right), 41,835 (L12, own Wallet `Max Limit: 41,835`, Raw Dump #297; +6,701, while the level-up popup said +9,727, so the popup is wrong again), 49,241 (L13, #311; popup +10,880, real +7,406), 57,366 (L14, #316; popup +12,070, real +8,125), 75,822 (L16, #351; L15 not read), 164,783 (L23, #358; the fit `133.33 × (L + 0.5)^2.25 + 2,664` from KQ-36 predicted 164,782 before this reading), 121,891 (L20), 294,147+ (L30+). The developer's own Wallet showed `Max Limit: 755,519` on 2026-11-24 (level not recorded; Q-10 is being measured on the R4 run). **When cold storage is at or over its cap, new crypto lands in the hot wallet** (where it can be stolen): Raw Dump #112 showed cold 14,241 over an 11,659 cap, hot 705, and the toast `Cold Storage is full. Upgrade your device to increase the limit.` The cap rose with level while the developer was still on Ghost I (Lv1–5), and Raider targets show the same caps by level, so it follows player level despite the message's wording. Cold storage can hold more than the cap: it showed 51,601 with a 3,714 cap after a 50k market pack (the cap presumably limits transfers in).
- **XP to next level = ceil(230 × (L + 1)^1.3544)** (found 2026-12-02, `GameFormulas.xpToNext`, Q-13 closed): exact on every known value below, and its running totals reproduce the guide's cumulative figures exactly (Lv 5 7,752, Lv 10 30,437, Lv 20 133,683, Lv 30 328,940). Lv 1 → 50 takes 999,910 XP. **Cheapest spend to Lv 50** (`cheapestXpPlan`): about 858K crypto, all ten downloadable apps unlocked one level at a time to about Lv 22 (a 1-level unlock pays ≈ 1.33 × L^-0.05 XP per crypto, nearly flat, so it hardly matters which app); Keygen only would take about 6.1M (Keygen to Lv 79). Ignores free mission and streak XP, and assumes a copy one level up can always be downloaded and that Keygen level doesn't cap unlocks (unverified). With hardware bought on the way (its XP counts: devices 0.25, networks 0.20 per crypto): device + network V ≈ 950K, VIII ≈ 1.2M, everything ≈ 2.1M (`unlockRouteCrypto`). Store only, no downloads (`storeOnlyCrypto`): every device and network first, then all 11 apps level by level to about Lv 18 ≈ 5.2M; software alone ≈ 5.8M; botnets never pay (1/6). Real money is left out on purpose (developer, 2026-12-02): Black Market stashes are capped at about 60K a day. Known values:  L1 589, L2 1,019, L3 1,504, L4 2,035 (derived from the Grid purchase, Raw Dump #67, then seen on a Lv4 target's Home `415 / 2035`, #107: target Homes show XP progress, so any target fills a level; one purchase can pass two levels, each paying its +10 OC/+10 Cr), L5 2,605, L6 3,209, L7 3,845, L8 4,510, L9 5,202, L10 5,919 (re-confirmed #194), L11 6,659 (#197), L12 7,421 (two Lv12 targets, #139, #228), L15 9,831 (a Lv15 target, #271), L10 5,919, L20 14,209, L30 24,079, L35 29,484, L38 32,860, L44 39,888.
- **Over-levelling hurts:** scans find targets near your level (exact window unknown, Q-12). (Spam income ignores your level: CLAUDE.md §3.7.) Hack rep falls off at a +6..+9 **software** gap (your offence vs their defence software, not player levels) and is zero at +10 (guide).
- **Botnet** tiers (spam slots): Free 2, Node 4, Cluster 8, Grid 16, Farm 28, Hive 44, Nexus 64. **Prices confirmed in game** (Raw Dumps #41–#66, 2026-11-27): Node 800 (needs Lv3), Cluster 3,500, Grid 15,000, Farm 42,000, Hive 95,000 (`Up to 21% fee at max slots`, Raw Dump #196), Nexus 180,000 (`Up to 30% fee at max slots`, 64 slots, Raw Dump #339: 0.5% × 62 = 31%, capped at 30%). Buying Hive (95,000) gave +15,833 XP = exactly 1/6 per crypto and took the developer to level 15 (#338–#340). The Store's own text gives the fee at max slots: Node 1%, Cluster 3%, Grid 7%, Farm 13%, exactly `0.5% × (slots − 2)`. **Ghost device prices match the guide** (Raw Dumps #74, #162): Ghost II 4,000 (5.0 GHz 16 Core) → +1,000 XP = **0.25 XP/crypto**, no rep; Ghost III 10,000 (5.2 GHz 18 Core) → +2,500 XP; next Ghost IV 18,000 (5.4 GHz 18 Core); `Purchased Ghost II successfully.` under the price. **Ghost Link network prices match the guide** (Raw Dumps #69–#72): II 3,000, III 7,000, IV 12,000 (`GameFormulas.NETWORK_PRICES`), each giving **0.20 XP per crypto** (+600, +1,400), no rep; Ghost Link II is DL 40 / UL 8 gbps, IV is DL 60 / UL 12, V is DL 80 / UL 16 at 20,000 (guide price, Raw Dump #294). The Store confirms with `Purchased Ghost Link III successfully.` under the price. SPAM EARNINGS shows `No fee` with 1 and 2 active Spam on a 20-slot Grid (Raw Dumps #83, #87), so the fee counts active Spam, not slots. With 3 active (Raw Dump #91) it shows `0.3% fee` `-50%` and `DAILY BOTNET FEES 2 / day` on 936/day: 0.5% × (3 − 2) = 0.5%, halved by the developer's Elite Pass = 0.25% (shown rounded to 0.3%), and 936 × 0.25% = 2.3 → 2. So the fee formula and the Elite −50% are both confirmed in game. 4 active (#94): `0.5% fee` `-50%`, 6/day on 1,248/day = 1% halved. 24 active (#254): `5.5% fee`, 851/day on 15,480/day = 11% halved. 5 active (#113): `0.8% fee`, 12/day on 1,584/day = 1.5% halved = 0.75%. Botnet purchases give **1/6 XP per crypto** (Node +133, Cluster +583) and no rep. There is a scaling fee on spam income up to 30% at Nexus. The Store shows e.g. `Botnet - Nexus / 64 slots / MAX TIER`.
- **Downloaded apps are activated manually** (developer, 2026-11-20). Activation writes **no log line**, so installed levels can rise with no `Purchased`/log evidence. **Both the Apps screen and the Store are reliable for your levels** (developer, 2026-11-20): Apps shows the installed level directly (plus `LOCKEDLVL N available <price> Crypto` for a downloaded version waiting to be activated, and `(+N)` bonuses); the Store shows next level, so subtract 1. They only disagree when one is stale (in dump #8 the developer had upgraded since the last Store scrape). Since 2026-11-24 the app reads both (`OwnAppsParser`, Raw Dump #29); the newest scrape wins.
- **XP from purchases:** software follows `0.2 × base × L^1.25` (§3; Keygen Lv26 41,459 Crypto → +7,045 XP fits), devices 0.25 XP/crypto, networks 0.20, botnets 1/6; Rep and Score unchanged. Score = floor(L × Rep^0.75) re-confirmed on two own-Home scrapes.
- **Rep per hack (Q-05, Raw Dumps #244–#253, one target: DrumsNblud, Lv8, FW 2, ENC 3):** bypass with Bypasser 5 (+3 gap) **+10**; Lv1 Rootkit upload landing **+15**; crack with Cracker 5 (+2 gap) **+25** (3,030 → 3,040 → 3,055 → 3,080; the score follows the score formula each time). A **steal gives no rep**: 111 stolen from AlexLeBoCon (+100 after gas) left rep at 3,080 (Raw Dumps #256–#258). Other gaps and virus levels still unmeasured.
- **Rep loss** per virus = min(500, 25×virus level). Seen at Lv1 (2026-11-27): GG.YoRo 421 → 371 after the developer's Lv1 Spam + Lv1 Rootkit (−50, Raw Dumps #81/#103; both uploads are in the developer's own log, #121), b1r9gm0d 584 → 559 after one Lv1 Spam (−25, #84/#105). Higher virus levels and the 500 cap are still guide-only. Daily loss cap 500, floor 50% of peak. AV restores 90%.
- **Daily missions are RNG** (developer, 2026-11-24): not worth modelling; the guide's spawn rates (80/50/20%) were dropped from the KB.

### Processes (developer, 2026-11-24)
- Finished uploads, downloads, password cracks and antivirus scans can all be deleted; nothing needs them afterwards. Keep the bypass row (its HACK button re-enters the device; guide).
- **Invalidated** rows: delete freely if the IP is masked, even partly. If the real IP shows, re-hack instead: the player may appear masked now, so that row can be the only copy of their real IP.
- **Tags** apply both ways between a player's masked process and their unmasked IP.
- After an **EMP** kills your process, the row must be deleted before that IP can be hacked again (bug or intended, unknown).

### Logs (developer, 2026-11-24)
- Wipe your own log after scraping it: anyone who bypasses you can read it and harvest your best targets.

---

## 3. Verified formulas & tables

**Store price — EXACT on all 71 real prices seen (Lv 1–35, every app; 2026-11-27, Q-09 closed; Raw Dumps #294/#295 added Keygen 7 = 7,530, Keygen 8 = 8,958, Firewall 6 = 6,985, Encryptor 3 = 3,901, Antivirus 6 = 8,731, 2026-11-28; #302–#318 added Keygen 9 = 10,440, 10 = 11,972, 11 = 13,551, Bypasser 9 = 13,919, Cracker 9 = 19,139, 2026-11-29):**
```
Price(app, L) = ceil(base(app) × L^1.3)              # offence and Keygen
              = ceil(ceil(base(app) × L^1.3) × 0.85) # defensive: Firewall, Encryptor, Antivirus, Proxy, Trace
base: Keygen 600, Firewall 800, Bypasser 800, Cracker 1100, Encryptor 1100,
      Antivirus 1000, Spam 1800, Siphon 1600, Rootkit 1400, Proxy 900, Trace 900
```
Found from the Keygen Lv1–6 prices of the R4 run (600, 1,478, 2,503, 3,638, 4,862, 6,163 = 600 × L^1.3). It also reproduces every older real price (Raw Dumps #6, #38, incl. Encryptor 19 = 42,973, previously unresolved) and all 9 LOCKED fees of Raw Dump #33 up to Lv 42 exactly, so the old cubic `(−L³ + 147L² + 6814L − 10212)/6` (right only at Lv 15–25, low above) is retired. The guide's low-level prices (Keygen L5 4,862) were right. `GameFormulas.storePrice`, tested on every real price in `KnowledgeBaseTest`.

**Low-level Store prices (Raw Dumps #41/#44, 2026-11-27, level 1 just after the R4 Ghost reboot):** Lv1 = base exactly (Spam 1,800, Siphon 1,600, Rootkit 1,400, Antivirus 850, Proxy 765, Trace 765; Keygen Lv1 cost 600). Lv2: Keygen 1,478, Bypasser 1,970, Cracker 2,709, Firewall 1,675, Encryptor 2,303, With Spam 4,433, Rootkit 3,448 and Proxy 1,885 (Raw Dump #55) all eight Lv2 prices fit one Keygen-unit value of **≈1,477.7** (only 1,477.65–1,477.83 satisfies all of them with offence round to nearest, defence ×0.85 round up; 1,477.5 would make Proxy 1,884). Keygen Lv4 = 3,638 (#79). Keygen Lv3 = 2,503, Bypasser Lv3 = 3,337 (#58; both fit a Keygen-unit value of 2,502.5–2,503.1). The cubic gives 666 at L2 and 1,921 at L3. Ghost II 4,000, Ghost Link II 3,000, Botnet Node 800. A "4-Day Black Hat Sale — 30% OFF" banner was showing and none of these prices were discounted, so the sale doesn't apply to Store upgrades.

**Leaderboard score — VERIFIED on 6 profiles:** `Score = floor(Level × Rep^0.75)`.

**Software XP — `0.2 × base × L^1.25` (× 0.85 defensive), the same for a Store purchase and a Keygen unlock** (2026-11-27; fits all 14 R4 readings and Keygen 26 = 7,045). The game keeps XP fractions (the bar rounds down), so single readings can be 1 off. Per crypto that is 0.2 × L^−0.05: 0.200 at Lv1, 0.193 Lv2, 0.189 Lv3, 0.170 Lv26. `GameFormulas.softwareXp`. Raw readings:

**Low-level XP (2026-11-27, Raw Dumps #43/#45):** Keygen Lv1 (600) → +120 XP, and the Keygen unlock of a downloaded Proxy Lv1 (fee 115 = ceil(15% × 765)) → +153 XP = 0.20 × the full Store price. So at Lv1 software XP is 0.20 XP/crypto, not 0.1717. Buying Keygen Lv2 (1,478) → +285 XP = 0.193/crypto, no rep (#54); Unlocking Bypasser Lv2 (fee 296, Store 1,970) → +380 XP = 0.193 again, +5 rep (#56), so XP = a per-level rate × the full Store price, the same for buying and unlocking: Lv1 0.200, Lv2 0.1929, Lv26 0.170. Predicted and confirmed: Cracker Lv2 unlock (Store 2,709) → +523 XP (#59/#60). Antivirus Lv1 unlock (fee 128 = ceil(15% × 850)) → +170 XP = 0.20, +5 rep (#95–#97). Firewall Lv2 unlock (fee 252 = ceil(15% × 1,675)) → +323 XP = 0.1929, +5 rep (#114/#115). LOCKED Lv1 fees Trace 115, Siphon 240 (#113); unlocking them gave +153 and +320 XP (0.20 × 765 and × 1,600), +5 rep each (#116–#120). Keygen Lv3 (2,503) → +473 XP = 0.189 (#80), so the rate keeps falling: Lv1 0.200, Lv2 0.193, Lv3 0.189. Spam Lv1 unlock (fee 270 = ceil(15% × 1,800)) → +360 XP = 0.20 × 1,800 again (Raw Dump #48). The Rootkit Lv1 LOCKED fee is 210 = ceil(15% × 1,400) (#49). Rootkit Lv1 unlock → +280 XP (0.20 × 1,400), +5 rep. LOCKED Lv2 fees (#50): Bypasser 296 = ceil(15% × 1,970), Cracker 407 = ceil(15% × 2,709), so the fee uses the Lv2 Store price and confirms those prices. Firewall Lv5 unlock (fee 827 = ceil(15% × 5,512)) → +1,017 XP (formula 1,016.8), +5 rep and +5 score (Raw Dumps #289–#292, 2026-11-28). Keygen Lv7 (7,530) → +1,366 XP (formula 1,366.1; 5,523 → level 12 with 230 left over), no rep (Raw Dumps #293–#296). At level 12 Score = floor(12 × 4,210^0.75) = 6,271 exactly. **2026-11-29 run (Raw Dumps #302–#318):** Keygen 9 (10,440) → +1,870 XP, Keygen 10 (11,972) → +2,134, Bypasser Lv8 unlock (2,232) → level 13, Cracker Lv8 unlock (3,069) → +2,960, Ghost IV (18,000) → +4,500 = 0.25/crypto → level 14; every step fits the formula (the level-up across Bypasser 8 shows 1 XP less than the exact sum, within the usual fraction). Each unlock +5 rep, purchases none. XP to next: L13 8,205, L14 9,008, L16 10,673 (#344), L23 17,025 (#352, as the formula predicts). Score L13 6,800, L14 7,330, both floor(L × Rep^0.75). Ghost V costs 28,000 (guide), 5.6 GHz 20 Core. **2026-12-04 (Raw Dumps #352–#361, level 23):** 18 more Store prices fit the formula exactly (Keygen 12/13/14 = 15,174/16,838/18,541, Firewall 12 = 17,198, Bypasser 14 = 24,721, Encryptor 14 = 28,893, Cracker 14 = 33,991, Spam 13 = 50,513, Siphon 9 = 27,838, Antivirus 11 = 19,198, Proxy 11 = 17,278, Trace 8 = 11,421, and the R3 run's Keygen 32–37 = 54,306/56,523/58,759/61,016/63,292/65,587 from the Store purchase history); all 4 LOCKED fees fit, and 6 Keygen unlock charges in the history fit 1-, 2- and 3-level jumps; network prices Lv 5/6/7 = 20,000/30,000/44,000 (guide); Ghost Link VII is 125/25 gbps, VIII 150/30 gbps at 60,000; Proxy Lv 10 24 h = 646 = ceil(10 × √10 × 24 × 0.85); login-streak day 5 paid 2,000 Crypto (Elite-doubled 1,000); score at Lv 23 = floor(23 × 11,952^0.75) = 26,291. The wallet's transaction history has filters (All, Theft (Gain), Theft (Loss), Store, …). Trace Lv3 in the Store: 3,192 (#339). **Mission claims pay exactly what the card shows** (Raw Dump #342): Bypass 6 Unique Firewalls → +1,000 Crypto, +200 XP, +90 rep. Rewards seen on mission cards match the guide table (Easy 250 / 100 XP / 30 rep, Medium 500 or 7 OC / 150 / 55, Hard 1,000 or 15 OC / 200 / 90); only the Easy upload mission's 3 OC hasn't shown up yet. Encryptor Lv2 → 7 unlock (fee 2,625, jump 5) → +2,129 XP (formula 2,128.9, defensive × 0.85), +5 rep (Raw Dumps #319–#321): the XP is the full Store-price XP of the target level, whatever the jump.

**Proxy activation on Ghost (Raw Dumps #45→#48):** 24 h at Proxy Lv1 cost 204 = ceil(10 × √1 × 24 × 0.85), so the price uses the real Proxy level, not Lv1 + the Ghost (+5). The Apps page then showed `ACTIVE` / `47h 58m`: the Ghost perk doubles the duration (guide's "lasts 2×" confirmed). Activation gave no XP. **Level-up reward: +10 OC and +10 Credits** (the popup's cold-storage figure doesn't match the wallet: Lv8 said +5,514 for a real +4,037, Lv10 said +7,536; developer: the popup is wrong. The popup, Raw Dump #162: `NEW LEVEL` `Level 8` `Your toolkit is growing.` `COLD STORAGE LIMIT +5,514 Crypto` `OVERCLOCKS +10` `CREDITS +10` `CLOSE`; it overlays the screen, so its text lands at the end of that screen's dump) (Lv2 and Lv3 both, Raw Dumps #48, #60; not the Elite daily, which would also bring 1,000 Crypto).

**Keygen XP:** a Keygen unlock pays the full XP of that level (same as buying it), per the formula above. Buying a non-Keygen app in the Store gives that same XP: Trace Lv2 bought for 1,885 → +364 XP (formula 363.9), no rep (Raw Dumps #322–#328, 2026-11-29, the developer's first non-Keygen Store purchase). The LOCKED Trace Lv5 fee then fell from 1,273 (jump 4) to 1,159 (jump 3) = ceil(18.68% × 6,200), as the fee formula predicts. **XP per crypto, best first** (R4 readings): Keygen unlocks 0.8–1.2 (smaller jumps best: FW 4→5 1.23, Bypasser/Cracker 8 0.96, Encryptor 2→7 0.81), devices 0.25, software bought in the Store ≈ 0.18–0.20 (Keygen 7 0.18, Trace 2 0.19), networks 0.20, botnets 1/6. A clanmate's "Keygen is the best XP per crypto" is wrong; it is only the one purchase that never runs out. Device upgrades give 0.25 XP/crypto, networks 0.20, botnets 1/6 (all R4-verified). The old flat ≈ 0.1717 XP/crypto was the formula's rate around Lv 20–30.

**Hack (bypass/crack) success — measured from the developer's logged attempts, in code (`TargetRecord.calculateSuccessProbability`):** modifiers (Apex +3, Rootkit −N, Cipher +3) just add up, order doesn't matter.
`delta = offence − defence`: ≥+6 → 95, +5 → 90, +4 → 82, +3 → 74, +2 → 66, +1 → 58, 0 → 50, −1 → 42, −2 → 34, −3 → 26, −4 → 18, −5 → 10, ≤−6 → 5: **symmetric**, 8 points per level from 50, 90 at ±5, 95/5 at ±6. **Checked against the game's own process rows** (2026-11-27/28, Raw Dumps #166, #202, #236, #241; finished rows keep their chance): bypasses 0 → 50 (×3), +1 → 58 (×2), +2 → 66 (×3), +3 → 74, −2 → 34, −4 → 18; cracks +1 → 58, +2 → 66, +4 → 82, −3 → 26 (#251). Bypasses and cracks use the same table. Until 2026-11-28 the table had −3 → 18 and ≤−4 → 5; −5 → 10 is assumed from the symmetry.

**Guide-derived exact fits (2026-11-21, reproduce every published cell):** Proxy activation `ceil(10 × √ProxyLv × hours × (1 − disc))` (2/6/12/24 h, 0/5/10/15%; matches the game at Lv 27: 104/297/562/1,061, Raw Dump #34, which also shows Stealth reserve `90h / 170h`, refill +1 h per 1.5 h off, activations stack with no cap); Spam slot fee `min(30%, 0.5% × (activeSpam − 2))` (confirmed in game 2026-11-27, Q-01 closed); Spam decay `100 − (day − 21) × 90/79` %, floor 10%; Spam income: the guide curve `8.85 + 2.89L + 0.0415L²` × gap multiplier (×1.41 at +10, ×0.5 at −10) hits all 17 guide cells, **but in the game the gap is victim level − Spam level and the curve is different** (measured 2026-11-22, CLAUDE.md §3.7). Store prices: offensive round to nearest (Bypasser 21 = 41,877.33 → 41,877), defensive ×0.85 round up (Proxy 21 = 40,045.2 → 40,046); Encryptor 19 → 42,975 vs the recorded "42,973/4" is unresolved. All in `GameFormulas`. (The Store cubic and its rounding notes here are superseded by the exact L^1.3 formula above.)

**Siphon % (measured 2026-11-22, Raw Dump #16, all 122 deployments):** `0.75 + 0.25 × L` fits Lv1/2/5/6/13/17/20; Lv25 = 6% (not 7%), so `GameFormulas.siphonPercent` caps at 6% from Lv21 (the line reaches 6% at Lv21; developer-accepted). **Max 700 siphon deployments** (developer). A siphon removed by the victim's AV vanishes from SIPHON EARNINGS with all its info; the game keeps no history.

**AV removal (guide, not in code):** AV−virus ≥+5 → 95, +4 → 90, +3 → 80, +2 → 70, +1 → 60, 0 → 50, −1 → 20, then −2% per level to a 5% floor at −9.

**Upload base seconds** (`NetworkSpeedUtils`, from an old benchmark: Lv20 virus vs a 15× network, ×15 to normalise to DSL):
tier 0..9 → 45,285 / 60,390 / 75,480 / 90,585 / 105,720 / 120,825 / 135,930 / 151,035 / 166,140 / 181,245 s, about +15,100 s per tier. Virus level scaling is `(L/20)^2.25`.

---

## 4. Screen text formats (from real captures)

Parser-facing descriptions of each game screen's accessibility text, mostly learned from Raw Dumps (CLAUDE.md §3.2). Fixtures for most of these live in `app/src/test/resources/fixtures/`.

**The game's UI in general**
- Game package: **`net.cncapps.hackex2`** (seen in dump #1).
- **The game UI is a WebView** (`android.webkit.WebView` → `android.view.View`/`TextView`/`EditText`), which is why game text contains HTML entities. A log screen is only ~20 nodes.
- **Log screen = one `EditText` holding the entire log** (dump #1: exactly 100 `[M-D H:MM]` lines, newest first), so one scrape captures the whole log, not just the visible part. **The game keeps only the last 100 lines** (developer-confirmed), and that includes non-entry lines such as ASCII-art graffiti or messages written to hackers. The log is editable text, so expect non-`[M-D H:MM]` lines and possibly hand-written/forged lines, especially in victim logs. Scrape often to avoid losing steals.
- **Log lines are NOT strictly chronological** (e.g. `[16:38] Uploaded…` sits below `[17:40]` lines). Entries are inserted when written, with the timestamp from when the device was accessed. Don't assume monotonic times.
- The log screen footer shows **`Last saved: YYYY-MM-DD HH:MM:SS` in UTC**, a full date usable to anchor log times.
- **Every screen's raw text ends with the bottom nav** `HOME`, `SCAN`, `PROCESSES`, `APPS`, `STORE`, `CREWS <n>` (n = unread crew messages). The nav buttons have view ids `nav-item-dashboard|scan|processes|apps|store|crews`. Parsers must never key on these words.
- **The bottom nav only appears on your OWN screens.** Target screens (Home/Wallet/Apps/Crew while CONNECTED) don't have it; they start with `CONNECTED`/`< back` + `DISCONNECT`.
- **Target Home (2026-11 format):** `> <user> _ [TAG]` on one line; `LVL` / `33` (a prestiged target puts its rank between them: `LVL` / `R1` / `48`, Raw Dump #28), `REP` / `20,000`, `SCORE` / `55,000` as label/value line pairs; SYSTEM INFO as label/value pairs. The Notepad button has desc `Notepad`, the avatar has desc `badge`.
- **Wallet:** the address is on its own line after `WALLET ADDRESS`; the balance line is mashed: `HHOT WALLET10,000 CryptoCCOLD STORAGESecured1,000 Crypto/ 362,654 max`; the transfer box has view id `steal-amount`.
- **Proxy panel (own Apps → Proxy, Raw Dump #34):** `Proxy`, `LVL 27`, description, `STEALTH MODE UNLOCKED`, `STATUS` `ACTIVE` `Lv27` `11h 43m`, `STEALTH RESERVE` `90h / 170h`, `Refills +1h per 1.5h with Stealth off`, `STEALTH OFF` + "Your Proxy still masks your IP.", `> Select Duration` `2h 104 Crypto` … `24h 1,061 Crypto`, "Activations stack — buy another while active to extend your timer past 24h. No cap." Appended after the Apps page text in the same snapshot.
- **Own Wallet (Raw Dumps #31, #32, 2026-11-24):** `// WALLET`, the address after `WALLET ADDRESS` / `?`, then `regen`; `H` / `HOT WALLET` / `<n> Crypto` and `C` / `COLD STORAGE` / `Secured` / `<n> Crypto` / `Max Limit: <cap> ⓘ` on separate lines; transfer box id `transfer-amount`. Collapsible `// Convert to Credits` (`RATE` `250 in-game Crypto = 1 in-game Credit`, `MONTHLY` `750 / 750 Credits (0 left)`, `Monthly limit reached. Resets on the 1st.`) and `// Transaction History` (per theft: `THEFT`, `Crypto stolen from another player`, shortened victim wallet `hxfec3...ace3`, `Network (Gas) Fee: -99 Crypto`, `+894`, `1h ago`; 10 rows then `LOAD MORE`). Classified WALLET; nothing is saved (no username).
- **Software:** `+ UPLOAD VIRUS 0 / 2 slots ▼` = **your** viruses on that target (0 after the target's AV wiped them; developer-confirmed); each app has an icon node whose desc is the lower-case app name, then name, description, `LVL n`, and a delta badge vs your **installed** level (downloaded-but-not-installed copies don't count). The parser **intentionally ignores** the badges.
- **Crew:** `// <name incl. emoji> Members`, then ip/role pairs. **Off-screen rows are still exposed** (bounds clamp to the screen height of 2244), so the whole roster is captured without scrolling. Rosters can contain masked IPs.

**Per screen**

**Home (target, connected):** each item is on its own line:
`CONNECTED`, `DISCONNECT`, `>`, `<username>`, `_`, optional `[TAG]`, `badge`, optional `R1`, `LVL 38`, `//`, `REP 6,000`, `25,000 SCORE`, optional `90,000 LIFETIME`, `// XP PROGRESS`, `16000 / 32860`, `49%`, `Wallet` `Apps` `Processes` `Log` `Crews`, `// SYSTEM INFO`, `IP`, `<ip>`, `DEVICE`, `Nova`, `NETWORK`, `Fiber`, `FIREWALL`, `Lv.24`, `ENCRYPTOR`, `Lv.25`.
- `REGEX_USER_HEADER` (`^\s*>\s*(.+?)$`) works because `\s*` spans the newline after `>`.
- The clan is found by the generic `[..]` fallback.

**Own home:** `> Name_`, `MY DEVICE`, `R<n>`, `LVL <n>`, REP, SCORE, `// CRYPTO`, `// CREDITS`, `// DAILY MISSIONS`.

**Software:** `<user>'s installed software`, `+`, `UPLOAD VIRUS`, `2 / 2 slots`, `▼`, then for each app: a lower-case id line (`antivirus`), `Antivirus`, description, `LVL 24`, delta badge (`=`, `+2`, `-6`, or `DEVICE-BOUND` for keygen).

**Wallet:** `<user>'s wallet`, `WALLET ADDRESS`, `<32-char addr>`, then `HHOT WALLET100 CryptoCCOLD STORAGESecured500 Crypto/ 29,124 max` all on one line.

**Store:** `// STORE`, `Notepad`, `Wallet:`/`<crypto>`, `Credits: <n>`, `UPGRADES/CREDITS/MARKET`; `// NEXT DEVICE`, `Apex VII`, `LVL 7`, specs, price; `// NEXT NETWORK`, `Null Route X`, `LVL 10`. **When maxed, the header drops NEXT** (`// NETWORK`), shows the item you own, and has `MAX TIER` instead of a price (dump #6: `Null Route XI` / `LVL 11` / `MAX TIER`). Software rows have view ids `sw-<n>`; `// BOTNET`, `Botnet - Nexus`, `64 slots`, `MAX TIER`; `// SOFTWARE`, then `<App>` `LVL <next>` description, price, `UPGRADE`. Keygen's description contains the STORE signature. **Botnet not maxed** (Raw Dump #41): the section shows the NEXT tier, `Botnet - Node`, `4 SLOTS` (upper case), the requirement line `Requires Level 3 • Up to 1% fee at max slots`, a description, `800 Crypto`, `BUY`. The parser stores it as `Botnet - Free (2 slots), next: Botnet - Node (4 slots)`. After a purchase (Raw Dumps #62–#66) the button reads `UPGRADE`, the requirement line becomes just the fee (`Up to 3% fee at max slots`), and a confirmation line `Upgraded to Botnet - Node.` follows the price.

**Scan (Raw Dump #24, fixture `scan_2026-11-22.txt`):** `// SCAN`, Notepad, `Wallet:`/`<crypto>`, `Credits:`/`<n>`, `SCAN`, `REFRESH SCAN`, `// SCAN RESULTS`, `12 targets` (10 default + crew Uplink +2), then one row per target `1.2.3.4 FW Lv.23 ENC Lv.24 >`; rows can be masked (`xxx.xxx.xxx.xxx`, `226.217.xxx.xxx`); **ENC is not default**: it shows because the developer is on an Apex reboot (guide: Null Route perk), ends with the bottom nav. **Default rows confirmed** (Raw Dump #153, Ghost reboot, fixture `scan_ghost_2026-11-27.txt`): `134.42.179.100 FW Lv.1 >`, no ENC; while scanning the button reads `SCANNING ...` and the old results stay listed. `BypassScreenParser` stores **every** unmasked row with its own FW (and ENC when shown) since 2026-11-27; masked and partly masked rows are skipped, and the row count includes the crew Uplink rows.

**Own Wallet → Transaction History (Raw Dump #123, 2026-11-27):** expanding `// Transaction History −` lists the full ledger, newest first, 3–5 lines per entry: category (`SPAM`, `KEYGEN`, `PURCHASE`, `PROXY`, `THEFT`, `MISSION`, `TRANSFER`, `CREW TREASURY`, `SIPHON`), description (`Collected spam earnings (5 deployments)`, `Siphon activation (Lv.1)` = a Keygen unlock, `Keygen upgrade (Lv.3)`, `Device upgrade (Lv.2)`, `Network upgrade (Lv.3)`, `Botnet upgrade: Botnet - Grid`, `Proxy activation (24hr)`, `Crypto stolen from another player`, `Daily mission reward`, `Crypto Stash (10K) from Black Market`, `Contributed to crew treasury`, `Siphon skimmed crypto`), an optional wallet (`hxd442...cba5`) and `Network (Gas) Fee: -34 Crypto` line, the signed amount (`+309`, `-240`), and an age (`just now`, `8m ago`), then `LOAD MORE`. Saves nothing today. It confirmed every R4 price and fee recorded above to the crypto, the 24 h Proxy activation (204), gas = floor(10%) on 343 → 34 and 428 → 42 (4 → none), and that Spam collects in small automatic batches.

**Own device / settings page (Raw Dump #146, fixture `own_device_2026-11-27.txt`, email and IP redacted):** `// MY DEVICE`, Notepad, Wallet/Credits, `> IP Address` / `IP` / `<your ip>`, `PROXY` `ACTIVE` `47h 8m Remaining`, `> System` with `DEVICE` `Ghost II` `Lv ` `2` specs + perk (`Ghost Strike`: "IP shown as [UNKNOWN] & immune to Trace in victim logs + last IP octet obfuscated in scanners without Proxy"), `NETWORK` `Ghost Link III` `Lv ` `3` `50 gbps / 10 gbps` + perk (`Dark Routing`: "Proxy treated as +5 levels vs Trace detection + 2x Proxy duration"), `> Reboot Protocol` (R-tier, lifetime score, badges), wallpapers, preferences, notifications, `> Account` (username, masked email: never commit it), sign-in methods, `> Subscription` (plan), help, game version `v1.10.3`. Classified `OWN_DEVICE`, saves nothing.

**Store, Black Market tab (Raw Dump #156, fixture `store_black_market_2026-11-27.txt`):** `// BLACK MARKET - DAILY ROTATION`, a sale banner (`4-DAY BLACK HAT SALE` `30% OFF` `FULL STOCK`), `Next rotation in` timer, then per item: name, `30% OFF`, rarity (`COMMON`/`UNCOMMON`/`RARE`), description, `<old> <new> Credits` (or `SOLD OUT`), `<bought>/<limit>`. Seen: Backdoor 40→28, Exploit Kit 50→35, IP Scrambler 200→140, Log Lock 12→8, Wallet Shield 150→105, System Purge 85→59, EMP Pulse 80→56, OC Pack 150 90→63, OC Pack 50 45→31 (sale price = floor(70%)); limits 4/day each, Crypto Stash 10K 2/2 and 40K 1/1 (sold out). Every full price matches the guide. **Credits tab (#157, `store_credits_2026-11-27.txt`):** `// CREDITS PACKS` ($0.99 = 100 … $49.99 = 6,000, +5% to +20%), `// SUBSCRIPTIONS` (plan, renewal), `// OC PACKS` (50 = 55 Cr, 150 = 125, 400 = 250, 1,000 = 500), `// WATCH & EARN` (3 Credits, 250 Crypto, 5 OC, each 0/4 a day), `// WALLPAPER PACKS`. Both tabs are classified `STORE_OTHER` and save nothing (before 2026-11-27 the Black Market looked like a Home screen and the Credits tab fell to UNKNOWN).

**Own Apps (Raw Dump #29, fixture `own_apps_2026-11-24.txt`):** `// APPS`, Notepad, `Wallet:`/`Credits:`, a SPAM row (`63` `/ 67` `+3` `Botnet - Nexus` `6,262/hr` `150,288/day`), a SIPHON row (`126` `76,789` `DEPLOYED EARNED`), `▼ Installed Applications`, `List view`/`Grid view`/`[-]`, then per app: name (Proxy/Spam/Siphon carry a trailing space), optional status lines (`ACTIVE` + `12h 27m`, `6,262/hr`, `76,789 siphoned`), `LVL <installed>`, optional `(+3)` (the Apex reboot perk on Bypasser and Password Cracker, developer-confirmed; a separate node beside the level, so `LVL` excludes it). The `+3` on the SPAM row at the top is different: extra Spam slots from crew-server RAM (64 Nexus + 3 = 67), only for players whose crew has RAM; R4 shows `32` `/ 32` `+4` on a 28-slot Farm (Raw Dump #289, 2026-11-28), so the crew RAM bonus is now +4, optional `LOCKEDLVL <n> available<price> Crypto`. On a Ghost reboot Proxy shows `INACTIVE` and `(+5)` (the Ghost perk, Raw Dump #46); not stored, like the Apex `(+3)`. Notepad and Message Encryptor have no level. Then `▼ Consumables` (name, description, `Use`, `x<count>`) and the bottom nav. The page contains "siphoned" and "DEPLOYED", which is why it's checked before the old Siphon signature. The Spam and Siphon earnings pages start with this same text.

**Bypass:** `// BYPASS FIREWALL`, `Firewall Lv.23`, `Encryptor Lv.24`, `Using Bypasser Lv.20`, `(+3)`, `Use Backdoor x<n>`. `Using Bypasser Lv.N` is the installed level; the `(+3)` is the Apex perk shown separately (Raw Dump #30: Lv.31 + (+3), with the Apps page also saying 31). Seen as a popup over the Scan results (fixture `bypass_apex_2026-11-24.txt`).

**Siphon:** `SIPHON EARNINGS`, `DEPLOYED 55`, rows `<ip> LV.10 5% 1,000 siphoned 1h ago`. Only about 6 rows are visible at once.

**Process, running rows (Raw Dumps #166–#171, fixture `processes_running_2026-11-27.txt`, 2026-11-27 layout):** `// PROCESSES`, Notepad, Wallet/Credits, `9 active tasks` (or `13 of 49 match` when filtered), `OC:` / `<n>`, `ALL`, a filter header that glues the IP to the count (`205.79.204.429 PROCESSES` = `205.79.204.42` + `9 PROCESSES`; it once became a junk record, fixed 2026-11-27), then per row: type (`Password Crack`, `Download`, `Upload`), the app name on its own line for downloads/uploads, `Lv.5`, status (`RUNNING`, `PAUSED`, `SUCCESS`), the target IP, **for bypass/crack the game's own success chance** (`26% chance`), progress `50%`, time left `17m 50s` (or `Paused`, or `Completed 8m ago`), `AD (4)`, `OC (12)` (overclocks needed to finish), `PAUSE`/`RESUME`; footer `REMOVE 13 PROCESSES`.

**Process, grouped view (Raw Dump #202, fixture `processes_grouped_2026-11-28.txt`):** rows grouped by target under a header that glues the IP to the count, singular or plural (`234.227.242.41 PROCESS` = `234.227.242.4` + `1 PROCESS`); each group ends with `HACK`; finished rows read `SUCCESS` / `Completed 19h 1m ago` and keep their `NN% chance`. The parser skips every `<x> PROCESS[ES]` line (the singular one created a junk record before 2026-11-28).

**⚠ Crew-server boosts in every R4 process time (developer, 2026-11-28):** the developer's crew server has CPU L3 (`+9% hack speed`) and NIC L3 (`+9% download/upload speed`) (Raw Dumps #25, #53; both L3 since at least 2026-11-22). So the bypass durations below are CPU-boosted and the download times NIC-boosted, as is the 2026-11-22 upload model; a player without crew upgrades is about 9% slower. Ratios (concurrency, level steps) are unaffected. The Antivirus scan (120 min on device Lv 3) matched the guide's unboosted table exactly, which suggests the CPU boost doesn't apply to scans. No surge was running: the last one was about 4 days before 2026-11-28 (developer), so every R4 reading carries exactly the L3 boost. Surges (+2 levels) would change these numbers.

**Concurrency measured (developer paused/resumed downloads, Raw Dumps #166–#171):** the time left on every other running download changed exactly by the guide's `1 + 0.75 × (n − 1)` ratio (9→8→7→6 downloads... observed 0.878 / 0.865 / 0.841 vs 0.880 / 0.864 / 0.842; resuming 5→7→8: 1.378 / 1.137 vs 1.375 / 1.136). Equal sharing (time ∝ n) is ruled out. The running Password Crack's time left only ticked down by the seconds elapsed, so downloads and cracks are separate pools (already developer-confirmed).

**Download times (Q-03, first measurement):** solo time = time left ÷ the concurrency multiplier ÷ the share still to do. Ghost Link III (50/10 gbps) from a Raider III • Cable victim, 8 downloads running (×6.25): Lv5 ≈ 343 s (Trace, Spam, Antivirus, Encryptor, Cracker, Bypasser all agree within ±3 s), Lv4 ≈ 194 s (Firewall, Proxy). Lv4→Lv5 = ×1.77, i.e. about level^2.6 at this range (uploads use level^2.25). Percentages are rounded, so Lv4 is ±8 s.

**Bypass durations (Q-04, first reading, Raw Dump #241):** 6 bypasses running at once (×4.75 concurrency), developer's Bypasser 5 on Ghost III; solo ≈ time left ÷ (1 − progress) ÷ 4.75: FW 3 (+2) ≈ 8 min, FW 5 (0) ≈ 24 min, FW 7 (−2) ≈ 1 h 36 min, FW 9 (−4) ≈ 5 h 16 min (shown `25h 0m 1s` at 0%, `OC (1000)`). Roughly ×3–4 per 2 levels of their Firewall. Targets' devices unknown.

**Antivirus scan time (Q-06, Raw Dumps #259, #264):** with nothing else running on a Ghost III (device Lv 3), an Antivirus Lv2 scan and an Antivirus Lv5 scan both showed `2h 0m 0s`: the AV level doesn't matter, and device Lv 3 = 120 min matches the guide table. **Overclocks skip exactly 90 s each:** the 2 h scan shows `OC (80)`, the 25 h bypass `OC (1000)`.

**Process rows show the game's own hack odds:** `Password Crack` `Lv.5` (H1k4run, Encryptor 5) with the developer's Cracker Lv2, no Rootkit: `26% chance`, which corrected the table's −3 entry (§3).

**Process:** `// PROCESSES`, `109 active tasks`, then blocks `Password Crack `/`Lv.8`/`DONE|INVALIDATED`/`<ip>`; downloads are `Download `/`Lv.6`/`DONE`/`DL:`/`Rootkit`/`<ip>`.

**Crew:** `// <Crew Name> Members`, then `<ip>` / `LEADER|OFFICER|MEMBER` pairs.

**Own crew page (Raw Dump #25, fixture `crew_server_2026-11-22.txt`):** role, `LEAVE`, crew name, `#TAG`, `SERVER ONLINE`, `37 / 40 members`, buffs, `CREW TREASURY` (`Upkeep 19,325/day (805/hr) · runway 42d 22h`), top contributors, `CREW SERVER` `LV 16 / 25`, then per part: name, `ON`, `L3`, effect, `<fund> / <next price>` (e.g. `829.8K / 1.1M`), next level + effect; `SERVER LOG` lines (`X contributed +N`, `Daily upkeep −N`). Classified CREW, saves nothing (no roster). **Crew server maths (measured from the crew's complete server log, Raw Dump #27, which balances to the treasury to the crypto):** price to reach part level k = base × k² (CPU/NIC 70K, RAM 120K, Uplink 45K, Storage 60K); upkeep/day = 0.5% of the total spent (Storage none), billed about daily for the hours since the last charge; re-confirmed 2026-11-28 (Raw Dump #298, server LV 17): after RAM went to L4 the page shows `Upkeep 28,925/day (1,205/hr)` = 0.5% × (CPU 980K + NIC 980K + RAM 3.6M + Uplink 225K) exactly, and next RAM L5 shows `3M` = 120K × 25; effects step by level: CPU/NIC +3% per level (L3 +9%, L4 +12%), RAM +1 Spam slot per level (L4 +4, L5 +5), Uplink L2 12 scan targets, L3 13; the newest `Daily upkeep −22,801` is a partial charge (about 19 h at the new rate); surge (+2 levels, CPU/NIC/Uplink only) = base × ((L+1)² + (L+2)²) × hours/1200 × (1 − 0/5/10% for 6/12/24 h; 6 h no discount, developer-confirmed); extending = same price; ending early = no refund. Prices on screen are rounded **down** to one decimal (RAM L3 1.08M shows "1M"). Server log line formats: `X contributed +N`, `X upgraded <Part> to L<n> −<price>`, `X started a <Part> Surge (24h) −N`, `X extended the <Part> Surge by 24h −N`, `X ended the <Part> Surge early (16h left)`, `X powered on <Part> · toggled 2×`, `Daily upkeep −N`, `X joined the crew` + `24H TENURE GATE`, `X is now getting crew buffs`, `X was removed from the crew`, `✓ BUFFS LIVE`; each followed by `<n>m|h|d ago`. Daily contributions top up to exactly 50,000. `GameFormulas.crewPartUpgradePrice/crewPartUpkeep/crewSurgePrice`. Re-checked on Raw Dump #53 (2026-11-27, RAM now L4): CPU L3 + NIC L3 + RAM L4 + Uplink L2 = 5.785M spent → upkeep 28,925/day exactly; next prices RAM L5 3M and Uplink L3 405K = base × k²; server `LV 17` = the sum of the part levels; RAM L4 = the `+4` on the Apps page Spam row.

**Log lines** (`[M-D H:MM] …`, newest first). The parser handles:
- `Accessed device at <ip>` (own log)
- `Device accessed from <ip|masked|[UNKNOWN]>[ [TRACED]]` (victim log)
- `Stole N Crypto from <W>` (own log; the only lines counted as income)
- `N Crypto transferred to <W>` (victim log; W is the **attacker's** wallet)
- `Cracking/Cracked password on <ip>`
- `Bypassed/Failed to bypass firewall on <ip>`
- `Downloaded/Downloading/Uploaded/Uploading LvN <App> from|to <ip>`

- `Failed to crack password on <ip>` (touches/creates the target, like failed bypass)

Lines seen in real data but **ignored**:
- `Password being cracked by <ip>...`
- `LvN <App> being uploaded|downloaded by <ip>...`
- `Used Backdoor|Exploit Kit on`
- `Backdoor blocked by <ip>'s firewall` (the game emits HTML entities like `&#39;`; decoded before parsing)
- `Purchased Keygen LvN`
- `Upgraded network to Harvest Node X`
- `Upgraded device to Ghost II` (Raw Dump #78). Botnet purchases and Keygen unlocks of downloads write **no** log line; buying Keygen does (`Purchased Keygen LvN`).

Since 2026-11-28 the Keygen and upgrade lines update the player profile (CLAUDE.md §3.4).

## 5. Developer Q&A (answered 2026-11-19)

**Game**
1. "Stole N" = what the **victim lost** (pre-gas-fee). Consistent across targets, so fine.
2. Raider / II / III targets **upload equally fast**. Rigorously confirmed.
3. Concurrent processes do get slower, but it's unknown whether that's overhead or bandwidth sharing. Not modelled (the app can't count processes). → **Measured 2026-11-27:** +75% of the base time per extra process in the same pool, exactly (§4).
4. Prestige names: see §2 (from the guide).
5. Player's own rebirth/hardware: not relevant to code; changes over time.
6. At max tier the Store shows the tier-11 network with **`MAX TIER`** instead of a price.
7. Masked IPs come from the other player's Proxy. Partial masks (1–3 octets) are possible; `[UNKNOWN]` means a Ghost-reboot attacker. Trace unmasks passively, not guaranteed.
8. Log timestamps are created when the device is accessed (your login, or an attacker's access).
9. Log times are **UTC+0**.
10. Spam payout vs level gap: measured since (2026-11-22, 17 uploads); see CLAUDE.md §3.7.
11. Virus performance penalty: in the guide (applies to the infected device; see follow-up F2).
12. Siphon list behaviour after an AV wipe: the developer says it's in the guide (see follow-up F3).
13. Proxy/Trace Store discount: irrelevant. Players download apps and unlock them with Keygen, which is always far cheaper.

**App**

14. Most-scraped screens: **target Home, Software, Wallet**.
15. Backups were broken (last file 14 Nov); fixed by the permanent signing key (B3).
16. Auto-backup is **crucial**. Export is for peace of mind or sending data elsewhere.
17. Old bundles with raw `ingests`: rarely used, but keep the compatibility.
18. The DB has **4,000+ targets**.
19. Wipe Database should ask for confirmation (done).
20. Keep the Good Spam slider behaviour as is.
21. **Remove search entirely while Recon or Good Spam is on** (done).
22. Crew: "if they're on that screen, they're in the crew" (see follow-up F4).
23. Knowledge Base will be built out. → Built 2026-11-21 (25 topics).
24. CI should run tests.
25. Test device: **the developer's phone (Android 17)**.

### Follow-up answers (2026-11-19)
- F1: Yes. The 14 Nov break coincided with an install needing an uninstall, caused by CI's throwaway signing key.
- F2: Viruses installed **on you** slow **your** processing. The only way to find out is to run Antivirus: its report lists every virus removed **and** every one not removed, so one scan shows 100% of the viruses on you (developer, 2026-11-22).
- F3: After a victim runs AV, the wiped siphon **disappears from SIPHON EARNINGS immediately** on your next scan. `SiphonTracker`'s "missing after a full scroll" logic matches this.
- F4: A crew's full name can't be correlated with a home-screen `[TAG]`. **Keep the current behaviour:** discard a Crew screen unless a member's clan is already known.
- F5: After a reboot you start at `<Line> I`; devices go to XII, networks to XI; R6+ mixed loadouts name each piece `<Line> <Roman>` (a bare line name = I).
- Log line example: `[11-19 16:09] Stole 1,226 Crypto from hx1a2b...9f0e`. The number is what the victim lost.
- The developer wanted an in-app **Raw Dump mode** instead of tethered logcat (built 2026-11-20, CLAUDE.md §3.2).
