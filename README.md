<div align="center">

# Killer Queen Creeper

*A server-side Creeper rework that turns sudden explosions into a 15-second countdown.*

[English](README.md) · [简体中文](README.zh_cn.md) · [繁體中文](README.zh_tw.md) · [日本語](README.ja_jp.md)

<a href="https://modrinth.com/mod/killer-queen"><img src="https://img.shields.io/badge/Download_on-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth"></a>

</div>

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/sunset-picnic.webp">
  <img src="docs/media/picnic.gif" alt="A creeper marks a pink sheep. The sheep hops over to the cake before the second explosion leaves a crater." width="100%">
</picture>

Remember the Creeper that sneaks up behind you and blows up before you can react? This mod reworks Creeper behavior with deep customization to fix three things:

1. Sudden deaths from Creepers with zero counterplay
2. Creepers falling off in the late game
3. Mechanics that feel a bit stale after more than a decade

In vanilla Minecraft, a surprise Creeper takes your life and your freshly built house at the same time. This mod splits getting hit from the actual detonation.

By default, when a Creeper explodes, it knocks nearby entities back and leaves a 15-second mark on them instead of breaking blocks right away. Visual and sound cues play while the timer counts down, and the blast goes off wherever the marked target is when time runs out. The detonation deals the exact base damage you would have taken from that initial hit, so familiar tricks like placing a block at your feet or blocking with a shield still work.

You also have clear ways to deal with the mark:

- **Drink milk:** removes the mark completely.
- **Stay in water:** cuts your base blast damage in half, and that explosion breaks no blocks.
- **Cats and ocelots:** immune to the mark.

Want to tune the challenge? OPs can turn on extra options in `/aste settings` (click **Killer Queen Creeper**):

- Turn off block damage from mark explosions
- Customize the countdown duration and mark transfer cap
- Chain reactions, because explosion is an art
- Charged Creeper lightning on initial hit and detonation
- More options, including restoring initial blast damage and tuning server announcements

Planned future option: **Baby Creeper**.

<p align="center">
  <a href="docs/media/sunset-picnic.webp"><img src="docs/media/sunset-picnic.webp" alt="A charged creeper and a pink sheep at a sunset picnic" width="49%"></a>
  <a href="docs/media/charged-strike.webp"><img src="docs/media/charged-strike.webp" alt="Lightning strikes the sheep while the cake is still standing" width="49%"></a><br>
  <a href="docs/media/waters-edge.webp"><img src="docs/media/waters-edge.webp" alt="A sheep with a charged mark standing in water beside a dock" width="49%"></a>
  <a href="docs/media/after-the-blast.webp"><img src="docs/media/after-the-blast.webp" alt="The sheep at the edge of the crater where the cake stood" width="49%"></a>
</p>

### Chain reaction

<picture>
  <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/chain-triptych.webp">
  <img src="docs/media/chain-relay.gif" alt="The blast moves left to right through pink, blue, and yellow sheep." width="100%">
</picture>

Filmed with explosion chains on, one target per blast, and a two-second mark. Chain reactions are off by default.

Watch the [charged creeper variant](docs/media/charged-chain-relay.gif) (flashing lightning). [Watch the high-frame-rate video](https://raw.githubusercontent.com/aste2d/killer-queen-creeper/main/docs/media/charged-chain-relay.mp4)

### Quick Setup & Accessibility

Drop the JAR into a **Fabric** or **Quilt** server's `mods/` folder and restart. Vanilla Java clients can join directly with no client mod or resource pack needed.

- Type `/aste settings` for the clickable settings menu, or `/aste` for loaded `aste` projects.
- Type `/aste accessibility` to turn on **Hearing Accessibility**, which adds a green bar for your own mark and an anonymous yellow bar for the soonest-detonating mark within 16 blocks.
- Menus, messages, and the in-game **Advancements** guide (Golden Carrot tab) automatically follow each player's language: English, 简体中文, 繁體中文, and 日本語.

### Technical Details

<details>
<summary><b>Full Mechanics & Edge Cases</b></summary>

- **Initial hit and range:** By default, a Creeper's first pop applies knockback and the mark without directly dealing explosion damage or breaking blocks. Normal Creepers check within **5 blocks**; Charged Creepers check within **8 blocks**. Solid blocks between the blast center and a target's eyes block the mark. Independent hazards like fall damage, fire, and lightning still apply.
- **Who can be marked:** Survival and Adventure players, plus eligible living mobs (each tracked independently). Creative and Spectator players are excluded. Cats and ocelots cannot be marked, though they can still be knocked back or struck by lightning.
- **Damage inheritance:** On initial hit, the mod records the vanilla Creeper base explosion damage (accounting for distance, exposure, and valid shield blocking). That stored base damage is applied on detonation, and armor or enchantments reduce it when the blast actually hits. Nearby bystanders take normal damage based on their distance and cover at the final blast spot.
- **Water and milk:** Drinking milk clears the mark. Entering water does not pause the timer; if the carrier is touching water at the exact moment of detonation, their base blast damage is halved and **that explosion** breaks no blocks. Leaving water early triggers normal land detonation. Lightning keeps its vanilla behavior.
- **Detonation and repeat hits:** Normal mark blast power is **3**; Charged mark blast power is **6**. Getting hit again while marked still applies knockback while keeping the original timer, stored damage, and blast power. A follow-up Charged Creeper hit electrifies an existing mark (adding sparks and lightning) without resetting the countdown.
- **Audio and visual cues:** Runs on a server-side timer with no potion effects, status icons, or resource packs. Vanilla green and light-green dust falls around marked targets (with extra particles in first-person view), and electrified marks add circling blue particles and sparks. A vanilla note-block hi-hat plays when marked, then speeds up at 6s, 4s, and 2s remaining (`2s -> 1s -> 0.5s -> 0.25s -> 0.15s`) with rising pitch.
- **Saving and clearing:** Marks and remaining ticks save with the entity. Player timers pause while offline and resume on rejoin. Mob conversions inherit existing marks. Dying, switching to Creative or Spectator, or clearing all status effects also removes the mark.

</details>

<details>
<summary><b>Default Settings & OP Controls</b></summary>

OPs can adjust all settings through clickable paginated menus in `/aste settings` (including custom seconds/caps and hover tooltips for chain reactions). Project-specific admin commands use the `kqc_` prefix, and full command help lives inside the in-game Advancements tab.

| Scope | Setting | Default & Behavior |
| :--- | :--- | :--- |
| Player | Hearing Accessibility | **Off**. Players can toggle visual progress bars anytime via `/aste accessibility` or the menu. |
| Player | Hide Announcements for Me | **Off**. Hides the join announcement for that player. |
| Server | Announcements | **First join only** (for both players and OPs). Also supports Every join, Never, or OPs only. |
| KQC | Creeper mode | **Killer Queen**. Also supports Both (initial blast and mark) and Vanilla. |
| KQC | Killer Queen mark limit | **Unlimited** (0). |
| KQC | Killer Queen Griefing | **On**. Controls block damage for land mark blasts and enabled initial pops (also respects vanilla `mobGriefing`). |
| KQC | Mark Duration | **15 seconds (300 ticks)**. Accepts any positive integer; applies to new marks. |
| KQC | Charged Creeper Initial Lightning | **Blast targets only**. Options: All / Nearby Victims Only / Self Only / Off. |
| KQC | Electrified Mark Detonation Lightning | **Blast targets only**. Options: All / Nearby Victims Only / Self Only / Off. |
| KQC | Explosion Chain Reaction | **Off**. Max new marks per blast: **0** (unlimited). Skip carrier's blast on transfer: **Off**. |
| KQC | Lightning Chain Reaction | **Off**. Max new marks per victim bolt: **0** (unlimited). Skip carrier's blast on transfer: **Off**. |

</details>

<details>
<summary><b>Charged Creepers & Chain Reactions</b></summary>

- **Real vanilla lightning:** Both lightning settings support `All`, `Nearby Victims Only`, `Self Only`, and `Off`.
  - On **initial hit**, `Self` is the Creeper and `Nearby Victims` are entities hit by the pop.
  - On **mark detonation**, `Self` is the carrier and `Nearby Victims` are determined at the final blast spot (carrying a mark indoors changes who gets struck).
  - Bolts are real vanilla lightning, so they can deal damage, convert mobs, start fires, and affect blocks. By default, a Charged Creeper's first hit can already deal lightning damage.
- **Chain reactions:** Both chains default to **Off** for regular survival. OPs can enable each independently with a non-negative integer cap (`0` means unlimited; `1` prioritizes the nearest eligible target per blast or per lightning bolt).
  - By default, the carrier detonates even when a mark spreads. Enable **Skip detonation if a mark spreads** to skip the blast after a successful transfer.
  - **Lightning Chain** only applies to bolts striking nearby victims during an electrified mark detonation (requires detonation lightning set to `All` or `Nearby Victims Only`).
  - When both chains are active, **Explosion Chain** resolves first. If it transfers and skips the blast, Lightning Chain does not run for that round.

</details>

<details>
<summary><b>Compatibility, Installation & Creator API</b></summary>

- **Server requirement:** Minecraft Java Edition dedicated server with **Fabric** or **Quilt**. Put the matching JAR in `mods/` and restart.
- **Verified versions (v1.7.45, 14 releases):**
  - `1.21.1`
  - `1.21.4`, `1.21.5`, `1.21.6`, `1.21.7`, `1.21.8`, `1.21.9`, `1.21.10`, `1.21.11` *(Note: `1.21.2` and `1.21.3` are not supported)*
  - `26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3`
- **Possible future ports:** Forge, NeoForge, and a standalone datapack.
- **Extending `/aste settings` (for mod & datapack creators):** Other `aste` projects and datapacks can declare boolean settings in server resources at `data/<namespace>/aste_settings/<setting>.json`, with personal/server scope, project grouping, and localized labels. Values sync to scoreboards and paginate automatically in the menu.

Build from source with `./gradlew build` for 1.21.4, or `python3 ports/build.py 26.3` for a port. Use JDK 21 for 1.21.x and JDK 25 for 26.x. JARs are written to `build/libs/`.

</details>

### License & Links

**All Rights Reserved**

> "You may freely include and redistribute Killer Queen Creeper as part of any modpack, without asking for permission."

- You may include and redistribute this mod in any modpack, and share the official [Modrinth page](https://modrinth.com/mod/killer-queen).
- Please do not reupload the files elsewhere or reuse the code or assets in other public projects without permission.

<div align="center">

By [**aste**](https://www.aste2d.com) · More projects on [Modrinth](https://modrinth.com/user/aste):
[Food Balance](https://modrinth.com/datapack/food-balance) · [Mooshroom Energy](https://modrinth.com/datapack/energy) · [Apple Enchant](https://modrinth.com/datapack/apple-enchant)

</div>
