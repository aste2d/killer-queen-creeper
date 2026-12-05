# Killer Queen Creeper

[English](README.md) · [简体中文](README.zh_cn.md) · [繁體中文](README.zh_tw.md) · [日本語](README.ja_jp.md)

<a href="https://modrinth.com/mod/killer-queen"><img src="https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth"></a>

**Killer Queen Creeper (KQC)** is a server-side mod that changes creeper explosions. In the default Killer Queen mode, a creeper knocks nearby targets back and applies a timed mark. After 15 seconds, the mark detonates at its carrier’s position. Milk removes the mark, water reduces the carrier’s detonation damage, and cats and ocelots are immune to marks.

| Property | Value |
| --- | --- |
| Author | aste |
| Edition | Minecraft Java Edition |
| Mod loaders | Fabric, Quilt |
| Installation | Dedicated server |
| Client requirements | Vanilla clients supported, no resource pack required |
| Interface languages | English, Simplified Chinese, Traditional Chinese, Japanese |
| License | All Rights Reserved, with permission to redistribute in any modpack |

## Behavior

### Initial explosion and marks

In Killer Queen mode, the initial explosion applies knockback and marks. Normal creepers check targets within 5 blocks, and charged creepers within 8 blocks. A block collision between the blast center and a target’s eyes prevents the mark from being applied. Survival and Adventure players and eligible living mobs can receive marks. Cats, ocelots, Creative players, and Spectator players are excluded from marking.

The initial explosion deals no direct explosion damage and causes no block damage in this mode. Fall damage, fire, and lightning remain separate sources of damage. Cats and ocelots can still receive knockback and lightning damage.

Each target has its own timer. Receiving another creeper hit while marked preserves the remaining duration, stored damage, and explosion power, while applying knockback again. A subsequent charged creeper hit adds electrical effects and enables the configured detonation lightning on the existing mark.

### Detonation and damage

When a mark is applied, the mod records the base damage calculated for the original explosion, including distance, exposure, and valid shield blocking. At detonation, this stored value is used for the carrier’s damage calculation. Damage reduction from armor and enchantments is evaluated at that time. Other entities receive explosion damage based on their distance and exposure to the detonation position.

Normal marks have an explosion power of 3, and marks initially applied by charged creepers have a power of 6. Block destruction follows the mod’s block-damage setting and the vanilla mob-griefing game rule.

### Removal and water

Completing the consumption of a milk bucket removes an active mark. If the carrier is touching water when the mark detonates, its base explosion damage is halved and that explosion cannot destroy blocks. Entering water leaves the timer running. Lightning retains its vanilla effects.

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

Hearing Accessibility is enabled per player through `/aste accessibility` or the settings menu. A green boss bar shows the player’s own mark. One yellow boss bar shows the earliest-expiring mark on another entity within 16 blocks. The bars omit entity names.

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

Explosion and lightning chain reactions are optional and default to off. Each has a separate propagation limit and an option to skip detonation when a mark spreads. A limit of 0 means unlimited. A positive limit prioritizes the nearest eligible targets, with 1 allowing one target per explosion or per lightning bolt. Successful application of a new mark also applies knockback.

After a mark ends or is removed, the entity cannot receive a chain-reaction mark for 10 game ticks, equivalent to 0.5 seconds at 20 ticks per second. It can receive another mark after this interval. If multiple sources transfer to the same target in the same game tick, the target receives one mark and one knockback, and each source counts the transfer as successful.

With **Skip detonation if a mark spreads** enabled, successful propagation skips the carrier’s detonation. If no eligible target is found, the mark detonates normally. Explosion propagation is processed first. If it succeeds and skips detonation, lightning propagation does not run for that event.

Lightning propagation applies to bolts directed at blast targets during an electrified mark detonation. It requires the detonation lightning option to be **Both** or **Blast targets only**. The propagation limit applies separately to each bolt.

## Settings

`/aste` displays the announcement. `/aste settings` opens the settings directory. Personal preferences are available to each player, and server and KQC settings require operator permission. Numeric values support manual input and increment/decrement buttons. KQC-specific commands use the `kqc_` prefix. Chain-reaction options include hover descriptions.

| Scope | Setting | Default |
| --- | --- | --- |
| Player | Hearing Accessibility | Off |
| Player | Dismiss announcements for me | Off |
| Server | Announcement | On First Join, for players and operators |
| KQC | Creeper mode | Killer Queen |
| KQC | Explosion block damage | On |
| KQC | Killer Queen mark limit | Unlimited (0) |
| KQC | Mark duration | 15 seconds (300 game ticks) |
| KQC | On charged creeper explosion | Blast targets only |
| KQC | On charged mark detonation | Blast targets only |
| KQC | Explosion chain reaction | Off |
| KQC | Targets per explosion | Unlimited (0) |
| KQC | Skip detonation if an explosion mark spreads | No |
| KQC | Lightning chain reaction | Off |
| KQC | Targets per bolt | Unlimited (0) |
| KQC | Skip detonation if a lightning mark spreads | No |

**Both** mode combines the initial explosion’s damage with mark application. **Vanilla** mode uses the vanilla creeper explosion. The block-damage setting also applies to initial explosions. Mark duration accepts positive integer seconds and affects newly applied marks. Announcement options are On First Join, Always, Never, and OPs Only.

## Advancements

The golden-carrot `aste` advancement tab contains the mod entry and command reference. The KQC branch includes three action-based advancements.

| Advancement icon | Unlock condition |
| --- | --- |
| Milk bucket | Drink a bucket of milk while marked and remove the mark. |
| Water bucket | Have an active mark detonate while touching water. |
| Cod — Natural Enemy | Tame a cat. |

## Gallery

Captured in Minecraft with BSL shaders on a lakeside spruce bridge. The sheep retain normal AI, health, and damage. The camera follows their movement smoothly. Recordings are approximately 57 fps; embedded animations are 50 fps. Rain is visible, but weather audio is muted.

| | |
| --- | --- |
| ![Green firework at the creeper](docs/media/creeper-mark-firework.webp)<br>**Green firework at the creeper** | ![Flashing mark at the feet](docs/media/mark-foot-ring.webp)<br>**Flashing mark at the feet** |
| ![Charged creeper before detonation](docs/media/charged-creeper-aura.webp)<br>**Charged creeper before detonation** | ![Mark propagation between sheep](docs/media/mark-propagation.webp)<br>**Mark propagation between sheep** |

### Knockback and delayed detonation

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/mark-foot-ring.webp">
  <img src="docs/media/marked-sheep.webp" alt="Knockback and delayed detonation" width="100%">
</picture>

The initial blast knocks the sheep back without direct explosion damage. A sparse green ring flashes with the countdown, and the mark detonates after the default 15 seconds.

[Video with sound](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/marked-sheep.mp4)

### Explosion chain reaction

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/mark-propagation.webp">
  <img src="docs/media/explosion-chain-reaction.webp" alt="Explosion chain reaction" width="100%">
</picture>

The mark spreads from the pink sheep to the blue sheep and then to the yellow sheep. This demonstration enables explosion chain reactions, uses three-second marks, and limits propagation to one target per explosion. Detonation is not skipped when a mark spreads.

[Video with sound](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/explosion-chain-reaction.mp4)

### Charged creeper and lightning

<details>
<summary>Animation — contains flashing lightning</summary>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/charged-creeper-aura.webp">
  <img src="docs/media/charged-creeper.webp" alt="Charged creeper and lightning" width="100%">
</picture>

The blue aura identifies the charged creeper. Lightning strikes the blast target, while the green firework appears at the creeper’s position. This recording uses a five-second mark; both lightning settings remain at Blast targets only.

[Video with sound](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/charged-creeper.mp4)

</details>

## Installation and compatibility

Install the JAR matching the game version in the `mods/` directory of a Fabric or Quilt dedicated server, then restart the server. Vanilla clients can connect directly. Menus, messages, and advancement text follow the player’s client language.

The v1.7.46 release provides builds for `1.21.1`, `1.21.4`–`1.21.11`, `26.1`, `26.1.1`, `26.1.2`, `26.2`, and `26.3`. The 1.21.2 and 1.21.3 releases are outside this version range. Forge, NeoForge, and a standalone datapack are possible future ports.

Other `aste` projects and datapacks can declare boolean settings in `data/<namespace>/aste_settings/<setting>.json`. Definitions specify player or server scope, project grouping, and translated labels. Values are stored in scoreboards, and the settings menu paginates automatically.

Source builds use `./gradlew build` for 1.21.4 or `python3 ports/build.py 26.3` for that port. The build requires JDK 21 for 1.21.x or JDK 25 for 26.x, and writes JARs to `build/libs/`. The developer documentation includes the settings format and build instructions. [Development documentation (Simplified Chinese)](docs/development.zh_cn.md)

## Author’s design notes

The following is a translation of aste’s original Chinese description.

> Remember the creeper that suddenly exploded behind you? This mod reworks creeper behavior and provides highly customizable settings to address the following problems.
>
> 1. Unpredictable sudden deaths caused by creepers.
> 2. Vanilla creepers offer very little interaction or room for player actions.
> 3. After more than a decade, their mechanics feel somewhat dull, with limited potential.
>
> — aste

The author has also proposed baby creepers as a possible future customization option.

## License and links

All Rights Reserved. The license permits including and redistributing Killer Queen Creeper as part of any modpack without requesting permission. All other rights are reserved. [License](LICENSE)

[Modrinth](https://modrinth.com/mod/killer-queen) · [Author’s website](https://www.aste2d.com) · [Other projects](https://modrinth.com/user/aste)

[Food Balance](https://modrinth.com/datapack/food-balance) · [Mooshroom Energy](https://modrinth.com/datapack/energy) · [Apple Enchant](https://modrinth.com/datapack/apple-enchant)
