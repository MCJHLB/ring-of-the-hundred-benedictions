# Ring of the Hundred Benedictions (AHB)

Minecraft Forge 1.20.1 mod — a derivative of **Ring of the Hundred Curses** (original author: KalebLangly) where the hundred curses are inverted into a hundred benedictions.

- modId: `ring_of_the_hundred_benedictions`
- Display name: Ring of the Hundred Benedictions (AHB)
- Loader: Forge (`javafml`), Forge `[47,)`
- Minecraft: `[1.20.1, 1.21)`
- Java: 17
- License: **GPL-3.0-only** (SPDX)
- Current author: M_JLB (same person who published this mod on MC 百科)

## Dependencies

- Forge 47+
- Curios `[5.11,)`
- Cloth Config `[11.1,)`
- Patchouli (optional, for the in-game handbook)

## Layout

- `src/` — Java sources (package `com.kaleblangley.ring_of_the_hundred_benedictions`)
- `resources/` — mod assets, data, `META-INF/mods.toml`, mixins config, refmap, `pack.mcmeta`, icon
- `tools/` — helper scripts used to regenerate handbook entries, icons, license text, cover image and to package the jar

## Attribution

- Original work: *Ring of the Hundred Curses* © KalebLangly, licensed under GPL-3.0.
- This derivative work: © 2026 M_JLB, licensed under GPL-3.0.
- A compatibility module for the original curses ring is bundled inside the released jar via Forge Jar-in-Jar (`META-INF/jarjar/`); it retains the original author and license metadata.

## License

The full license text is in [`LICENSE`](./LICENSE).
