# Killer Queen Creeper

<a href="https://modrinth.com/mod/killer-queen"><img src="https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth"></a>
<a href="https://discord.gg/EDyrpjbCv4"><img src="https://img.shields.io/badge/Join-Discord-5865F2?style=for-the-badge&logo=discord&logoColor=white" alt="Join Discord"></a>
<a href="https://github.com/aste2d/killer-queen-creeper"><img src="https://img.shields.io/badge/Star_on-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Star on GitHub"></a>
<a href="https://ko-fi.com/aste2d"><img src="https://img.shields.io/badge/Support_on-Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Support on Ko-fi"></a>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/cover-still.webp">
  <img src="docs/media/cover.webp" alt="Creeper ambush and escape into water" width="100%">
</picture>

Killer Queen Creeper changes creeper explosions into delayed detonations. It runs on the server; players can join with a vanilla client and no resource pack.

Mark duration in this video is set to 3 seconds in mod settings due to picture size limits.

Read in other languages: [简体中文](https://github.com/aste2d/killer-queen-creeper/blob/main/README.zh_cn.md) · [繁體中文](https://github.com/aste2d/killer-queen-creeper/blob/main/README.zh_tw.md) · [日本語](https://github.com/aste2d/killer-queen-creeper/blob/main/README.ja_jp.md)

## Gameplay

With the default settings, a creeper explosion knocks nearby creatures back and leaves a **15-second mark**. The initial blast deals no explosion damage and breaks no blocks. When the timer ends, the mark explodes at its carrier’s position.

The mark stores the damage the original blast would have dealt. Distance, cover, and shield blocking at the first blast still matter; armor and enchantments are applied when the mark detonates.

- **Milk:** drink a bucket of milk to remove the mark.
- **Water:** be in water when the mark detonates to halve its base damage to you and prevent that explosion from breaking blocks. Water does not remove the mark.
- **Cats and ocelots:** immune to marks.

Marks affect players and other living mobs. Creative and Spectator players are not marked.

### Countdown and hearing accessibility

A ring of green points flashes at the carrier’s feet with each countdown sound. The cues become faster as detonation approaches. Blocks hide the ring. A green firework at the creeper’s position signals that it has applied a new mark; the firework itself deals no damage.

Enable **Hearing Accessibility** in `/aste settings` or with `/aste accessibility` to show a green boss bar for your own mark and one yellow bar for the next nearby mark to detonate within 16 blocks. The bars do not name the marked creatures.

## Lightning

Charged creeper explosions and electrified mark detonations have independent lightning settings. Both default to **Blast targets only**. Targets are determined separately for each explosion at its current position.

| Option | Charged creeper explosion | Electrified mark detonation |
| --- | --- | --- |
| Both | Creeper and blast targets | Mark carrier and blast targets |
| Blast targets only | Blast targets | Other entities hit by the detonation |
| Creeper only / Mark holder only | Creeper’s position | Carrier’s position |
| Off | Lightning disabled | Lightning disabled |

These bolts use vanilla lightning behavior, including damage, mob conversion, fire ignition, and effects on blocks. A charged creeper can therefore deal lightning damage during its initial explosion under the default settings.

## Chain reactions

Explosion and lightning chain reactions are **off by default**. When enabled, they spread marks to eligible targets and apply knockback. Each has its own target limit: 0 allows unlimited targets; 1 selects the nearest eligible target.

**Skip detonation if a mark spreads** prevents the carrier’s explosion after a successful transfer. If no eligible target is found, the mark detonates normally. Lightning propagation requires mark-detonation lightning to be set to **Both** or **Blast targets only**.

## Settings

Open `/aste settings` to change personal preferences or select Killer Queen Creeper. Server and mod settings require operator permission. Numeric settings have −/+ buttons and accept typed values. `/aste` shows the announcement.

<details>
<summary>Default settings</summary>

| Scope | Setting | Default |
| --- | --- | --- |
| Player | Hearing Accessibility | Off |
| Player | Dismiss announcements for me | Off |
| Server | Announcement | On First Join, for players and operators |
| Mod | Creeper mode | Killer Queen |
| Mod | Explosion block damage | On |
| Mod | Killer Queen mark limit | Unlimited (0) |
| Mod | Mark duration | 15 seconds (300 game ticks) |
| Mod | On charged creeper explosion | Blast targets only |
| Mod | On charged mark detonation | Blast targets only |
| Mod | Explosion chain reaction | Off |
| Mod | Targets per explosion | Unlimited (0) |
| Mod | Skip detonation if an explosion mark spreads | No |
| Mod | Lightning chain reaction | Off |
| Mod | Targets per bolt | Unlimited (0) |
| Mod | Skip detonation if a lightning mark spreads | No |

**Both** mode combines the initial explosion’s damage with mark application. **Vanilla** mode uses the vanilla creeper explosion. The block-damage setting also applies to initial explosions. Mark duration accepts positive integer seconds and affects newly applied marks. Announcement options are On First Join, Always, Never, and OPs Only.

</details>

## Advancements

The golden-carrot `aste` advancement tab contains the mod entry and command reference. The Killer Queen Creeper branch includes three action-based advancements.

| Advancement icon | Unlock condition |
| --- | --- |
| Milk bucket | Drink a bucket of milk while marked and remove the mark. |
| Water bucket | Have an active mark detonate while touching water. |
| Cod — Natural Enemy | Tame a cat. |

## Gallery

Screenshots show the current green firework and foot-ring cues. The chain-reaction recording below shows an earlier visual version of the mod.

| | |
| --- | --- |
| ![Green firework at the creeper](docs/media/creeper-mark-firework.webp)<br>**Green firework at the creeper** | ![Flashing mark at the feet](docs/media/mark-foot-ring.webp)<br>**Flashing mark at the feet** |
| ![Charged creeper before detonation](docs/media/charged-creeper-aura.webp)<br>**Charged creeper before detonation** | ![Mark propagation between sheep](docs/media/mark-propagation.webp)<br>**Mark propagation between sheep** |

### Charged creeper chain reaction

<details>
<summary>Animation — contains flashing lightning</summary>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/charged-chain-still.webp">
  <img src="docs/media/charged-chain-reaction.webp" alt="Charged creeper chain reaction" width="100%">
</picture>

A charged creeper starts a chain reaction through the pink, blue, and yellow sheep. Explosion chain reactions are enabled, with two-second marks and one propagation target per explosion. Successful propagation does not skip detonation. Both lightning settings use Blast targets only. Chain reactions are disabled by default.

[Video](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/charged-chain-reaction.mp4)

</details>

## Design intent

Remember the creeper that suddenly exploded behind you? This mod reworks creeper behavior and provides highly customizable settings to address the following problems.

1. Unpredictable sudden deaths caused by creepers.
2. Vanilla creepers offer very little interaction or room for player actions.
3. After more than a decade, their mechanics feel somewhat dull, with limited potential.

I may add baby creepers as a configurable option in a future version.

<details>
<summary>Installation and compatibility</summary>

Install the JAR matching the game version in the `mods/` directory of a Fabric or Quilt dedicated server, then restart the server. Vanilla clients can connect directly. Menus, messages, and advancement text follow the player’s client language. Interface languages: English, Simplified Chinese, Traditional Chinese, and Japanese.

The v1.7.46 release provides builds for `1.21.1`, `1.21.4`–`1.21.11`, `26.1`, `26.1.1`, `26.1.2`, `26.2`, and `26.3`. The 1.21.2 and 1.21.3 releases are outside this version range. Forge, NeoForge, and a standalone datapack are possible future ports.

</details>

<details>
<summary>Technical details</summary>

### Initial explosion and marks

In Killer Queen mode, the initial explosion applies knockback and marks. Normal creepers check targets within 5 blocks, and charged creepers within 8 blocks. A block collision between the blast center and a target’s eyes prevents the mark from being applied. Survival and Adventure players and eligible living mobs can receive marks. Cats, ocelots, Creative players, and Spectator players are excluded from marking.

The initial explosion deals no direct explosion damage and causes no block damage in this mode. Fall damage, fire, and lightning remain separate sources of damage. Cats and ocelots can still receive knockback and lightning damage.

Each target has its own timer. Receiving another creeper hit while marked preserves the remaining duration, stored damage, and explosion power, while applying knockback again. A subsequent charged creeper hit adds electrical effects and enables the configured detonation lightning on the existing mark.

### Detonation and damage

When a mark is applied, the mod records the base damage calculated for the original explosion, including distance, exposure, and valid shield blocking. At detonation, this stored value is used for the carrier’s damage calculation. Damage reduction from armor and enchantments is evaluated at that time. Other entities receive explosion damage based on their distance and exposure to the detonation position.

Normal marks have an explosion power of 3, and marks initially applied by charged creepers have a power of 6. Block destruction follows the mod’s block-damage setting and the vanilla mob-griefing game rule.

### Removal and water

Marks are also removed on death, on switching to Creative or Spectator mode, and by clearing all status effects. Mark data and remaining ticks are saved with the entity. Player timers pause while offline and resume on login. Mob conversions inherit an active mark.

### Particles, sounds, and hearing accessibility

Marked entities display a sparse ring of 12 green points at their feet. The ring flashes with each countdown cue, rather than remaining visible continuously. On Minecraft 1.21.4 and later it uses full-bright vanilla trail particles, which are occluded by blocks. The 1.21.1 build uses green dust in the same ring layout; its appearance depends on lighting. Electrified marks retain blue particles and electric sparks. When a creeper successfully applies at least one new mark, one green small-ball firework appears at the creeper’s position. This firework is visual only and adds no damage. Mark carriers do not emit fireworks. All cues use vanilla client resources.

A note-block hi-hat plays when a mark is applied. Subsequent intervals decrease as detonation approaches, with the pitch increasing over the countdown.

| Time remaining | Sound interval |
| --- | --- |
| More than 6 seconds | 2 seconds |
| 4–6 seconds | 1 second |
| 2–4 seconds | 0.5 seconds |
| Final 2 seconds | 0.25 seconds |
| Final four cues | 0.15 seconds |

### Chain reactions

Explosion and lightning chain reactions are optional and default to off. Each has a separate propagation limit and an option to skip detonation when a mark spreads. A limit of 0 means unlimited. A positive limit prioritizes the nearest eligible targets, with 1 allowing one target per explosion or per lightning bolt. Successful application of a new mark also applies knockback.

After a mark ends or is removed, the entity cannot receive a chain-reaction mark for 10 game ticks, equivalent to 0.5 seconds at 20 ticks per second. It can receive another mark after this interval. If multiple sources transfer to the same target in the same game tick, the target receives one mark and one knockback, and each source counts the transfer as successful.

With **Skip detonation if a mark spreads** enabled, successful propagation skips the carrier’s detonation. If no eligible target is found, the mark detonates normally. Explosion propagation is processed first. If it succeeds and skips detonation, lightning propagation does not run for that event.

Lightning propagation applies to bolts directed at blast targets during an electrified mark detonation. It requires the detonation lightning option to be **Both** or **Blast targets only**. The propagation limit applies separately to each bolt.

### Settings integration and builds

Other `aste` projects and datapacks can declare boolean settings in `data/<namespace>/aste_settings/<setting>.json`. Definitions specify player or server scope, project grouping, and translated labels. Values are stored in scoreboards, and the settings menu paginates automatically.

Source builds use `./gradlew build` for 1.21.4 or `python3 ports/build.py 26.3` for that port. The build requires JDK 21 for 1.21.x or JDK 25 for 26.x, and writes JARs to `build/libs/`. The developer documentation includes the settings format and build instructions. [Development documentation (Simplified Chinese)](docs/development.zh_cn.md)

</details>

## License

**All Rights Reserved**

**You are free to:**

- Include Killer Queen Creeper in **any modpack**.
- Share the official [Modrinth page](https://modrinth.com/mod/killer-queen).
- Modify the code for **personal use**.

**Without permission, you may not:**

- Redistribute the project or its files separately from a modpack.
- Reuse the code or assets in another public project.

See [LICENSE](https://github.com/aste2d/killer-queen-creeper/blob/main/LICENSE) for the full terms.
