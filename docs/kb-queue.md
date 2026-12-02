# Knowledge Base queue

Everything we know that the in-app Knowledge Base doesn't say yet (or says less exactly), gathered on 2026-12-02
from `docs/game.md`, the Raw Dumps, the developer's answers, and a fresh full read of hackex.net/guide (one page,
26 sections, all read). Owned by the developer: say "add KQ-12" (or "add 12–18", or "drop 7") and Claude adds it to
the KB, then deletes the item here. Nothing in this file is in the app yet.

Each item: **where it would go** · what it says · `badge` it would carry · where it comes from.
Badges: `MEASURED` (real numbers), `CONFIRMED` (you, from play), `CALCULATED` (our formula), `GUIDE` (hackex.net/guide,
unchecked), `UNKNOWN` (would become an open question).

Already left out on purpose: the guide's Spam earnings table (wrong shape, we use our measured model), mission spawn
rates (dropped by you, missions are RNG), real-money costs of levelling (you: impossible in practice), and anything
parser- or screen-text-specific (KB writing rules).

---

## A. Our own data the KB doesn't have yet

### Siphon strategy
- **KQ-01** · Siphon (Strategy box) · Siphons never decay and don't use botnet slots (only the 700-deployment total and the 2 virus slots per victim limit them), so every extra Siphon on an active player is income that keeps coming. Before you log off for the night, queue up as many Siphon uploads as you can on active targets: they finish while you sleep and start skimming straight away. No badge (your recommendation; the no-decay and 700 cap facts are already `CONFIRMED` in the KB) · guide §25 + you, 2026-12-02

### Spam
- **KQ-02** · Spam · Add the newer in-game readings to "Earnings by level": Lv 1 on victims 3/4/6/12 → 13/14/15/18; Spam Lv 5 on victims 2–28 → 21…36. `MEASURED` · Raw Dumps #83–#148, #200, #254
- **KQ-03** · Spam · One small disclaimer at the bottom: the model reads 1/hr high at Spam Lv 5 (real top is 36, model 37); probably rounding. `MEASURED` · same
- **KQ-04** · Spam · Spam collections land in your **hot wallet** in small automatic batches, where they can be stolen: one theft took 1,861 right after a 1,841 collection. Stash after big collections. `MEASURED` · Raw Dump #297 wallet history
- **KQ-05** · Spam · Your own Spam Earnings page shows your current fee % and daily fee, already halved if you have the Elite Pass. `MEASURED` · Raw Dumps #91, #94, #254

### Siphon
- **KQ-06** · Siphon · Tip: uninstalling an old low Siphon and re-uploading at your current level can double or triple what that victim pays you (2% at Lv 5 vs 5.75% at Lv 20). `GUIDE` (maths `CALCULATED`) · guide §10
- **KQ-07** · Siphon · Scythe device: siphons drain 2× (move the Scythe note here from Reboot so Siphon players see it). `GUIDE` · guide §26

### Rootkit
- **KQ-08** · Rootkit · Your crack rows on the Processes page show the Rootkit at work, e.g. "Lv.2 (−1 def)", so you can check the debuff landed. `MEASURED` · Raw Dump #336
- **KQ-09** · Rootkit · Badge upgrade: "Effect: up to −3" → `MEASURED` (the debuff table is measured at Lv 1, 2, 3, 6); "Who benefits: you and every crewmate" stays `GUIDE` unless you confirm it.

### Virus rules
- **KQ-10** · Virus rules · Rep loss: "−25 per Lv 1 virus" seen twice in game (−50 for a Lv 1 Spam + Lv 1 Rootkit, −25 for one Lv 1 Spam). Add as a measured note under the guide table. `MEASURED` · Raw Dumps #81–#105
- **KQ-11** · Virus rules · The performance penalty hits your **network** speed too, not only your device: downloads and uploads slow as well. `GUIDE` · guide §3

### Uploads & downloads
- **KQ-12** · Uploads & downloads · First download times: Lv 5 ≈ 5 min 43 s and Lv 4 ≈ 3 min 14 s alone on Ghost Link III (with a +9% crew NIC); each level up costs about level^2.6 at this range. Replaces "formula unknown" with a first reading. `MEASURED` · Q-03, Raw Dumps #166–#171
- **KQ-13** · Uploads & downloads · Badge upgrade: "Crew-server NIC +3% per level" → `MEASURED` (+9% at L3, +12% at L4 seen on the crew page). · Raw Dumps #25, #298
- **KQ-14** · Uploads & downloads · Guide's worked example: a 2-minute DSL transfer takes ~1 min 20 s on Cable, 24 s on 5G, ~13 s on Fiber, ~6 s on Quantum Link. `GUIDE` · guide §13

### Bypass & crack
- **KQ-15** · Bypass & crack · First bypass durations alone, Bypasser 5 on a Ghost III: FW 3 ≈ 8 min, FW 5 ≈ 24 min, FW 7 ≈ 1 h 36 min, FW 9 ≈ 5 h 16 min, i.e. roughly ×3–4 per 2 levels of their Firewall (with a +9% crew CPU). `MEASURED` · Q-04, Raw Dump #241
- **KQ-16** · Bypass & crack · First hack rep readings on a Lv 8 target: bypass at +3 = +10 rep, crack at +2 = +25, a steal = 0. `MEASURED` · Q-05, Raw Dumps #244–#258
- **KQ-17** · Bypass & crack · Tip: the Processes page shows the game's own success chance on every bypass and crack row, so you can check the odds before waiting it out. `MEASURED` · Raw Dumps #166, #202, #236, #241
- **KQ-18** · Bypass & crack · Badge upgrade: "Crew-server CPU +3% per level" → `MEASURED`. · Raw Dumps #25, #298
- **KQ-19** · Bypass & crack · Guide's device example: a 10-min Raider bypass takes ~6 min 40 s on Raider II, 2 min on Bolt II, ~43 s on Nova III, ~26 s on Nova Ultra (part of it is already there; add the missing steps). `GUIDE` · guide §12

### Processes
- **KQ-20** · Processes · Each row shows how many Overclocks would finish it right now and how many ads you can still watch on it; a 25-hour bypass needs 1,000 OC. `MEASURED` · Raw Dumps #166, #241
- **KQ-21** · Processes · What you see in game: rows read Running, Paused, Success, Failed or Invalidated; a grouped view puts each target's rows under one header with its HACK button; filters show "13 of 49 match". `MEASURED` · Raw Dumps #166, #202
- **KQ-22** · Processes · Filters (from the guide): chips Targets, All, Bypass, Crack, Download, Upload, Antivirus; advanced status filters; the Targets pin; "Include Targets" toggle. `GUIDE` · guide §14

### Antivirus
- **KQ-23** · Antivirus · Badge upgrade: the scan-time table → `MEASURED` at device Lv 3 (exactly 2 h). Note "a 2-hour scan needs 80 Overclocks". `MEASURED` · Raw Dumps #259, #264

### Consumables & Black Market
- **KQ-24** · Consumables · Badge upgrade: the Black Market prices in the table → `MEASURED` (every full price seen in game matches). · Raw Dump #156
- **KQ-25** · Consumables · Where consumables come from: the Black Market, the Hacker/Elite weekly drops, the Starter Kit, and (Vector network) a free one per daily login. `GUIDE` · guide §4, §8, §9, §26
- **KQ-26** · Premium · Black Market rotation: 5–6 items a day, weighted by rarity (Common ~71%, Uncommon ~52%, Rare ~30% chance to appear); daily limits of 4 for most items; flash sales are 30% off (rounded down) and can show full stock; turn on Black Market notifications to catch them. Limits and sale `MEASURED`, odds `GUIDE` · Raw Dump #156, guide §7
- **KQ-27** · Premium · Sales never apply to Store upgrades: a 30%-off Black Hat Sale left every software, device and network price unchanged. `MEASURED` · Raw Dumps #41/#44
- **KQ-28** · Premium · Crypto Stash: both stashes give 100 Crypto per Credit (no "better value" in the 40K), land in cold storage even above your cap, and can't be siphoned. Seen limits: 2 × 10K and 1 × 40K a day. `MEASURED` (limits, cold storage) + `GUIDE` (price) · Raw Dumps #123, #297, guide §7

### Proxy & Trace
- **KQ-29** · Proxy · On a Ghost reboot the activation price uses your real Proxy level, not +5: 24 h at Lv 1 cost 204. Activations give no XP. `MEASURED` · Raw Dumps #45–#48
- **KQ-30** · Proxy · When your Stealth reserve runs out, your Proxy stays at full mask but you show up in scans again. Stealth needs an active Proxy. `GUIDE` · guide §15
- **KQ-31** · Proxy · The Apps page warns you before an upgrade forfeits a running activation. `GUIDE` · guide §15

### Keygen
- **KQ-32** · Keygen · Update the fee text: now exact on 32 real LOCKED prices, jumps 1 to 13 (was "all 9"). The jump counts from your **installed** level, ignoring loadout bonuses: Proxy Lv 1 (+5 Ghost) to 5 costs the same as Trace Lv 1 to 5. `MEASURED` · Raw Dumps #33, #173, #289, #343
- **KQ-33** · Keygen · You hold one downloaded copy per app: a new download replaces the old locked copy (that's what makes the Rootkit mission trick work). `CONFIRMED` · your playbook
- **KQ-34** · Keygen · New open question: does your Keygen level cap which levels you can unlock? (A Proxy 14 copy is waiting on Keygen 10.) `UNKNOWN` · Raw Dump #343

### Software
- **KQ-35** · Software · Message Encryptor is crew-wide: if the hacked member has it, every chat post shows [Message Encrypted]; some crews require it. Make Proxy + Message Encryptor a crew standard. `GUIDE` · guide §2, §18

### Wallet
- **KQ-36** · Wallet · Cold storage cap formula ≈ 133.33 × (level + 0.5)^2.25 + 2,664: within 4 Crypto of every cap we know from Lv 1 to 30, so it can fill the table for every level (Q-10). The Lv 4 reading of 6,897 (from a target's wallet) disagrees (formula 6,596) and should be re-checked. `CALCULATED` · caps from Raw Dumps #52–#351
- **KQ-37** · Wallet · The level-up popup's "Cold storage +N" number is wrong every time (Lv 12 said +9,727, real +6,701); check your Wallet for the real cap. `MEASURED` · Raw Dumps #162, #297, #311, #316
- **KQ-38** · Wallet · The "Cold Storage is full, upgrade your device" message is misleading: the cap follows your player level, not your device. `MEASURED` · Raw Dump #112
- **KQ-39** · Wallet · Steals under 10 Crypto pay no gas (10% rounds down to 0). `MEASURED` · Raw Dump #123
- **KQ-40** · Wallet · Your Wallet's transaction history lists everything: steals with gas, Spam collections, Siphon skims, every purchase and unlock fee, mission rewards, stashes and crew contributions. Good for checking what you actually earn. `MEASURED` · Raw Dumps #123, #297
- **KQ-41** · Wallet · The Wallet:, Credits: and OC: badges at the top of every page are shortcuts (Wallet opens the transfer). `GUIDE` · guide §5

### Logs
- **KQ-42** · Logs · More lines for the table: "Purchased <App> LvN" for every Store software purchase, "Upgraded device/network to …", "Used Backdoor/Exploit Kit on …", and the victim-side "Firewall bypassed via backdoor from <ip>". Botnet purchases and Keygen unlocks write nothing. `MEASURED` · Raw Dumps #78, #141, #317, #327
- **KQ-43** · Logs · Your own log can show a masked target (e.g. an upload to xxx.xxx.xxx.xxx) when their Proxy is on. `MEASURED` · game.md §2

### Scanning
- **KQ-44** · Scanning · Badge upgrade: "Crew-server Uplink +1 target per level" → `MEASURED` (L2 = 12 targets, next L3 = 13). · Raw Dump #298

### Reputation & score
- **KQ-45** · Reputation · Measured rep amounts: bypass +10 (at a +3 gap), crack +25 (+2), Lv 1 Rootkit landing +15, a Keygen unlock +5, a steal 0, Store purchases 0, mission claims exactly as shown. `MEASURED` · Raw Dumps #56–#342
- **KQ-46** · Reputation · Conflict to note: the guide says uploads give a flat 5 rep, but a Lv 1 Rootkit landing gave +15. `MEASURED` vs `GUIDE` · Raw Dumps #244–#253
- **KQ-47** · Reputation · Guide's example: a Lv 5 player with 1,000 rep outscores a Lv 20 player with 1 rep (≈ 889 vs 20). `CALCULATED`
- **KQ-48** · Reputation · Usernames: 3–20 characters, letters, numbers, underscore and hyphen. `GUIDE` · guide §20

### Leveling
- **KQ-49** · Leveling · Level-ups also give 2 wallpapers per device level. `GUIDE` · guide §21

### Missions & streaks
- **KQ-50** · Missions · Mission types seen: Upload Spam/Siphon/Rootkit to N devices; Bypass N unique firewalls; Crack N unique passwords; Download N software. Several hack missions can come up on the same day (Bypass + Crack together was seen). `MEASURED` · own Home dumps
- **KQ-51** · Missions · Badge upgrade: "Reset at midnight UTC" → `MEASURED` (the Home countdown lands on 00:00 UTC). · own Home dumps
- **KQ-52** · Missions · The streak counter keeps counting past 7 (Day 135 seen) while the 7 rewards repeat. `MEASURED` · own Home dumps

### Devices & networks
- **KQ-53** · Hardware · Ghost line specs: Ghost II 5.0 GHz 16 cores, III 5.2/18, IV 5.4/18, V 5.6/20; Ghost Link II 40/8 gbps, III 50/10, IV 60/12, V 80/16. Prices match the standard line up to Ghost V (28,000) and Ghost Link V (20,000). `MEASURED` · Raw Dumps #69–#74, #162, #294, #314
- **KQ-54** · Hardware · Badge upgrade: device prices to Lv 5 and network prices to Lv 5 → `MEASURED`.
- **KQ-55** · Hardware · Hardware purchases give no rep. `MEASURED`

### Crews & crew server
- **KQ-56** · Crews · Your crew page shows the treasury's runway (days of upkeep left) and a live server log. `MEASURED` · Raw Dumps #25, #298
- **KQ-57** · Crews · Uplink scans reach further above your level, not just more targets; Storage keeps working while the server is offline; only leaders and officers spend the treasury; contributions are permanent. `GUIDE` · guide §19

### Reboot
- **KQ-58** · Reboot · What carries over, more precisely: this month's and the rolling 3-month leaderboard progress, contacts, and your badge and R-number shown everywhere (R1–R5 as dots, bold R-number past R5). `GUIDE` · guide §26
- **KQ-59** · Reboot · After the R4 reboot you start with 3,000 Crypto, the four starter apps, your Credits, OC and inventory intact. `MEASURED` · Raw Dumps #45–#47

### Premium
- **KQ-60** · Premium · Full subscription contents: Hacker Pass weekly 2 Backdoor, 1 Exploit Kit, 1 Wallet Shield, 1 System Purge, monthly 1 IP Scrambler; Elite Pass weekly 3 Backdoor, 2 Exploit Kit, 1 Wallet Shield, 1 System Purge, 1 EMP, monthly 2 IP Scramblers; first Scrambler on subscribing; changes apply at renewal. Elite's 1,000 Crypto a day is `MEASURED` (wallet history), the rest `GUIDE` · guide §9, Raw Dump #297
- **KQ-61** · Premium · Starter Kit contents: 250 Credits, 10,000 Crypto, 200 OC, 3 Backdoors, 2 Exploit Kits, 1 Wallet Shield; once per account; reminder 8 h before it expires. `GUIDE` · guide §8

---

## B. Housekeeping

- **KQ-62** · `docs/knowledge-base-prep.md` "Things to watch for in the guide": add the guide's other self-contradictions found on 2026-12-02: Stealth "invisible entirely" vs "while the reserve lasts"; Encryptor upgrade kills all cracks vs only higher-level ones (the KB uses the second); Lv 20 Proxy "costs no more" vs its own table (it does cost more); rep gap by player level (Tips) vs software level (Reputation); Proxy rep bonus on any hack vs downloads/uploads only; "Black Market is the only source" vs subscription drops; "up to 50% more" Spam vs its own +40–42%; Node fee 1.0% vs its own 0.8% example; Crypto Stash 40K "best value" (same rate as 10K); Rootkit "Encryptor only" in a tip vs both elsewhere.
- **KQ-63** · Open question Q-05 (hack rep): move the first readings (KQ-16, KQ-45) into the question so it shows what's still missing.
