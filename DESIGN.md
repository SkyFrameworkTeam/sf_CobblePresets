# Design — CobblePresets

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

I made this mod to cover saving and applying sets of 4 moves for Cobblemon Pokémon from the summary screen.

## Key design decisions

I decided everything. Claude only wrote and reviewed the code following my instructions to carry out the whole process. Everything has been reviewed and supervised by me, in every mod I create.

Technical details recorded in the project notes:

- Client-only: move presets on Cobblemon's Summary screen (mixin on the Summary screen + accessors for private Kotlin fields).
- Applying a preset uses Cobblemon's own packets (`BenchMovePacket`, `RequestMoveSwapPacket`), so the server validates it; party only.
- Tooltip drawn at z=2000 because Cobblemon draws the Summary widgets at z=1000.

## Problems found while using it

The tooltip was drawn behind Cobblemon's menu; it was fixed by drawing it on top.

## Permissions

No commands.

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
- Versioning: `mod_version` in `gradle.properties`.
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [README.md](README.md)
